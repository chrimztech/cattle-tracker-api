package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.cattle.CattleResponse;
import zm.ac.unza.cattle.dto.farm.FarmRequest;
import zm.ac.unza.cattle.dto.farm.FarmResponse;
import zm.ac.unza.cattle.entity.Farm;
import zm.ac.unza.cattle.entity.User;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.FarmRepository;
import zm.ac.unza.cattle.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FarmService {

    private final FarmRepository farmRepo;
    private final CattleRepository cattleRepo;
    private final UserRepository userRepo;

    /**
     * Read access is open to any authenticated user; only write operations below are
     * ownership-gated via findAndCheck.
     */
    @Transactional(readOnly = true)
    public List<FarmResponse> list(String userId, boolean isAdmin) {
        return farmRepo.findAllByOrderByCreatedAtDesc().stream()
            .map(f -> FarmResponse.from(f, cattleRepo.countByFarmId(f.getId())))
            .toList();
    }

    @Transactional(readOnly = true)
    public FarmResponse get(String farmId, String userId, boolean isAdmin) {
        Farm farm = farmRepo.findById(farmId)
            .orElseThrow(() -> new ResourceNotFoundException("Farm not found: " + farmId));
        return FarmResponse.from(farm, cattleRepo.countByFarmId(farmId));
    }

    @Transactional
    public FarmResponse create(FarmRequest req, String userId) {
        User owner = userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Farm farm = Farm.builder()
            .name(req.name())
            .owner(owner)
            .ownerName(req.ownerName())
            .ownerPhone(req.ownerPhone())
            .ownerEmail(req.ownerEmail())
            .address(req.address())
            .latitude(req.latitude())
            .longitude(req.longitude())
            .farmSizeHectares(req.farmSizeHectares())
            .notes(req.notes())
            .build();
        farm = farmRepo.save(farm);
        return FarmResponse.from(farm, 0L);
    }

    @Transactional
    public FarmResponse update(String farmId, FarmRequest req, String userId, boolean isAdmin) {
        Farm farm = findAndCheck(farmId, userId, isAdmin);
        farm.setName(req.name());
        farm.setOwnerName(req.ownerName());
        farm.setOwnerPhone(req.ownerPhone());
        farm.setOwnerEmail(req.ownerEmail());
        farm.setAddress(req.address());
        farm.setLatitude(req.latitude());
        farm.setLongitude(req.longitude());
        farm.setFarmSizeHectares(req.farmSizeHectares());
        farm.setNotes(req.notes());
        farm = farmRepo.save(farm);
        return FarmResponse.from(farm, cattleRepo.countByFarmId(farmId));
    }

    @Transactional
    public void delete(String farmId, String userId, boolean isAdmin) {
        Farm farm = findAndCheck(farmId, userId, isAdmin);
        farmRepo.delete(farm);
    }

    @Transactional(readOnly = true)
    public List<CattleResponse> getCattle(String farmId, String userId, boolean isAdmin, String baseUrl) {
        if (!farmRepo.existsById(farmId)) {
            throw new ResourceNotFoundException("Farm not found: " + farmId);
        }
        return cattleRepo.findByFarmIdOrderByRegisteredAtDesc(farmId)
            .stream().map(c -> CattleResponse.from(c, baseUrl)).toList();
    }

    private Farm findAndCheck(String farmId, String userId, boolean isAdmin) {
        Farm farm = farmRepo.findById(farmId)
            .orElseThrow(() -> new ResourceNotFoundException("Farm not found: " + farmId));
        if (!isAdmin && (farm.getOwner() == null || !farm.getOwner().getId().equals(userId))) {
            throw new ResourceNotFoundException("Farm not found");
        }
        return farm;
    }
}
