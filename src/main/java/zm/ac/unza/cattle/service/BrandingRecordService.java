package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.branding.BrandingRequest;
import zm.ac.unza.cattle.dto.branding.BrandingResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.BrandingRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.BrandingRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandingRecordService {

    private final BrandingRecordRepository brandingRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<BrandingResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return brandingRepo.findByCattleIdOrderByBrandingDateDesc(cattleId)
            .stream().map(BrandingResponse::from).toList();
    }

    @Transactional
    public BrandingResponse add(String cattleId, BrandingRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        BrandingRecord record = BrandingRecord.builder()
            .cattle(cattle)
            .brandingDate(req.brandingDate())
            .method(req.method())
            .identifierCode(req.identifierCode())
            .performedBy(req.performedBy())
            .notes(req.notes())
            .build();
        return BrandingResponse.from(brandingRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        BrandingRecord record = brandingRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Branding record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Branding record not found for this cattle");
        brandingRepo.delete(record);
    }
}
