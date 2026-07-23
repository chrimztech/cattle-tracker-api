package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import zm.ac.unza.cattle.dto.cattle.CattleRequest;
import zm.ac.unza.cattle.dto.cattle.CattleResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.CattleImage;
import zm.ac.unza.cattle.entity.Farm;
import zm.ac.unza.cattle.entity.User;
import zm.ac.unza.cattle.exception.BadRequestException;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleImageRepository;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.FarmRepository;
import zm.ac.unza.cattle.repository.UserRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CattleService {

    private final CattleRepository cattleRepository;
    private final CattleImageRepository imageRepository;
    private final UserRepository userRepository;
    private final FarmRepository farmRepository;
    private final FileStorageService fileStorage;
    private final AnimalEmbeddingService embeddingService;

    @Value("${app.ai.min-images-for-activation:3}")
    private int minImagesForActivation;

    @Transactional(readOnly = true)
    public Page<CattleResponse> list(String search, String breed, String gender, String location,
                                     int page, int size, String baseUrl, UserPrincipal principal) {
        Cattle.Gender genderEnum = null;
        if (gender != null && !gender.isBlank()) {
            try { genderEnum = Cattle.Gender.valueOf(gender.toUpperCase()); } catch (IllegalArgumentException ignored) {}
        }
        PageRequest pr = PageRequest.of(page, size);
        boolean isFarmOwner = hasRole(principal, "ROLE_FARM_OWNER");
        if (isFarmOwner) {
            List<String> farmIds = farmRepository.findByOwnerIdOrderByCreatedAtDesc(principal.getId())
                .stream().map(Farm::getId).toList();
            if (farmIds.isEmpty()) return new PageImpl<>(Collections.emptyList(), pr, 0);
            return cattleRepository.filterByFarmIds(farmIds, search, breed, genderEnum, location, pr)
                .map(c -> CattleResponse.from(c, baseUrl));
        }
        return cattleRepository.filter(search, breed, genderEnum, location, pr)
            .map(c -> CattleResponse.from(c, baseUrl));
    }

    @Transactional
    public List<CattleResponse> bulkCreate(List<CattleRequest> requests, String userId, String baseUrl) {
        User user = userRepository.findById(userId).orElse(null);
        return requests.stream().map(req -> {
            if (cattleRepository.existsByCattleId(req.cattleId())) return null;
            Farm farm = resolveFarm(req.farmId());
            String owner = resolveOwner(req.owner(), farm);
            String location = resolveLocation(req.farmLocation(), farm);
            Cattle cattle = Cattle.builder()
                .cattleId(req.cattleId()).owner(owner).dateOfBirth(req.dateOfBirth())
                .gender(req.gender()).color(req.color()).weightKg(req.weightKg())
                .breed(req.breed()).hornStatus(req.hornStatus())
                .farmLocation(location).notes(req.notes())
                .farm(farm).registeredBy(user).build();
            return CattleResponse.from(cattleRepository.save(cattle), baseUrl);
        }).filter(r -> r != null).toList();
    }

    public void assertCattleAccess(String cattleId, UserPrincipal principal) {
        if (!hasRole(principal, "ROLE_FARM_OWNER")) return;
        Cattle cattle = cattleRepository.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        checkOwnership(cattle, principal);
    }

    private void checkOwnership(Cattle cattle, UserPrincipal principal) {
        if (!hasRole(principal, "ROLE_FARM_OWNER")) return;
        if (cattle.getFarm() == null || cattle.getFarm().getOwner() == null
            || !cattle.getFarm().getOwner().getId().equals(principal.getId())) {
            throw new ResourceNotFoundException("Cattle not found");
        }
    }

    @Transactional(readOnly = true)
    public CattleResponse get(String id, String baseUrl, UserPrincipal principal) {
        Cattle cattle = findById(id);
        checkOwnership(cattle, principal);
        return CattleResponse.from(cattle, baseUrl);
    }

    @Transactional
    public CattleResponse create(CattleRequest req, String userId, UserPrincipal principal, String baseUrl) {
        if (cattleRepository.existsByCattleId(req.cattleId())) {
            throw new BadRequestException("Cattle ID '" + req.cattleId() + "' already exists");
        }
        User user = userRepository.findById(userId).orElse(null);
        Farm farm = resolveFarm(req.farmId());
        if (farm != null) checkFarmOwnership(farm, principal);
        String owner = resolveOwner(req.owner(), farm);
        String location = resolveLocation(req.farmLocation(), farm);
        Cattle cattle = Cattle.builder()
            .cattleId(req.cattleId()).owner(owner).dateOfBirth(req.dateOfBirth())
            .gender(req.gender()).color(req.color()).weightKg(req.weightKg())
            .breed(req.breed()).hornStatus(req.hornStatus())
            .farmLocation(location).notes(req.notes())
            .farm(farm).registeredBy(user).build();
        cattle = cattleRepository.save(cattle);
        return CattleResponse.from(cattle, baseUrl);
    }

    @Transactional
    public CattleResponse update(String id, CattleRequest req, UserPrincipal principal, String baseUrl) {
        Cattle cattle = findById(id);
        if (!cattle.getCattleId().equals(req.cattleId()) && cattleRepository.existsByCattleId(req.cattleId())) {
            throw new BadRequestException("Cattle ID '" + req.cattleId() + "' already exists");
        }
        Farm farm = req.farmId() != null ? resolveFarm(req.farmId()) : cattle.getFarm();
        if (farm != null && req.farmId() != null) checkFarmOwnership(farm, principal);
        String owner = resolveOwner(req.owner(), farm);
        String location = resolveLocation(req.farmLocation(), farm);
        cattle.setCattleId(req.cattleId());
        cattle.setOwner(owner);
        cattle.setDateOfBirth(req.dateOfBirth());
        cattle.setGender(req.gender());
        cattle.setColor(req.color());
        cattle.setWeightKg(req.weightKg());
        cattle.setBreed(req.breed());
        cattle.setHornStatus(req.hornStatus());
        cattle.setFarmLocation(location);
        cattle.setNotes(req.notes());
        cattle.setFarm(farm);
        cattle = cattleRepository.save(cattle);
        return CattleResponse.from(cattle, baseUrl);
    }

    @Transactional
    public void delete(String id, UserPrincipal principal) {
        Cattle cattle = findById(id);
        checkOwnership(cattle, principal);
        cattle.getImages().forEach(img -> fileStorage.delete(img.getFilename()));
        cattleRepository.delete(cattle);
    }

    @Transactional
    public List<CattleResponse.ImageRef> addImages(String cattleId, List<MultipartFile> files, UserPrincipal principal, String baseUrl) {
        Cattle cattle = findById(cattleId);
        checkOwnership(cattle, principal);
        List<CattleImage> saved = new ArrayList<>();
        int extracted = 0;

        for (MultipartFile file : files) {
            String filename = fileStorage.store(file);
            CattleImage img = CattleImage.builder()
                .cattle(cattle).filename(filename)
                .contentType(file.getContentType()).sizeBytes(file.getSize()).build();
            img = imageRepository.save(img);
            saved.add(img);

            try {
                if (embeddingService.saveEmbeddingForImage(cattleId, img.getId(), file)) {
                    extracted++;
                }
            } catch (Exception e) {
                log.warn("Embedding extraction failed for image {}: {}", img.getId(), e.getMessage());
            }
        }

        if (extracted > 0) {
            long totalEmb = embeddingService.countForCattle(cattleId);
            if (totalEmb >= minImagesForActivation && !"AI_ACTIVE".equals(cattle.getAiStatus())) {
                cattle.setAiStatus("AI_ACTIVE");
                cattleRepository.save(cattle);
            } else if ("PENDING_IMAGES".equals(cattle.getAiStatus())) {
                cattle.setAiStatus("PROCESSING_IMAGES");
                cattleRepository.save(cattle);
            }
        }

        return saved.stream()
            .map(img -> new CattleResponse.ImageRef(img.getId(), baseUrl + "/api/cattle/" + cattleId + "/images/" + img.getId()))
            .toList();
    }

    @Transactional(readOnly = true)
    public CattleImage getImage(String cattleId, String imageId) {
        CattleImage img = imageRepository.findById(imageId)
            .orElseThrow(() -> new ResourceNotFoundException("Image not found"));
        if (!img.getCattle().getId().equals(cattleId)) {
            throw new ResourceNotFoundException("Image not found for this cattle");
        }
        return img;
    }

    @Transactional
    public void deleteImage(String cattleId, String imageId, UserPrincipal principal) {
        assertCattleAccess(cattleId, principal);
        CattleImage img = getImage(cattleId, imageId);
        fileStorage.delete(img.getFilename());
        imageRepository.delete(img);
    }

    private Cattle findById(String id) {
        return cattleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + id));
    }

    private Farm resolveFarm(String farmId) {
        if (farmId == null || farmId.isBlank()) return null;
        return farmRepository.findById(farmId).orElse(null);
    }

    private String resolveOwner(String requestedOwner, Farm farm) {
        if (requestedOwner != null && !requestedOwner.isBlank()) return requestedOwner;
        if (farm != null && farm.getOwnerName() != null && !farm.getOwnerName().isBlank()) return farm.getOwnerName();
        return requestedOwner != null ? requestedOwner : "";
    }

    private String resolveLocation(String requestedLocation, Farm farm) {
        if (requestedLocation != null && !requestedLocation.isBlank()) return requestedLocation;
        if (farm != null && farm.getAddress() != null && !farm.getAddress().isBlank()) return farm.getAddress();
        return requestedLocation != null ? requestedLocation : "";
    }

    private void checkFarmOwnership(Farm farm, UserPrincipal principal) {
        if (hasRole(principal, "ROLE_FARM_OWNER")) {
            if (farm.getOwner() == null || !farm.getOwner().getId().equals(principal.getId())) {
                throw new BadRequestException("You can only assign cattle to your own farms");
            }
        }
    }

    private boolean hasRole(UserPrincipal principal, String role) {
        return principal != null && principal.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals(role));
    }
}
