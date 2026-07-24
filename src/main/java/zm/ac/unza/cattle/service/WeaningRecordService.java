package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.weaning.WeaningRequest;
import zm.ac.unza.cattle.dto.weaning.WeaningResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.WeaningRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.WeaningRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeaningRecordService {

    private final WeaningRecordRepository weaningRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<WeaningResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return weaningRepo.findByCattleIdOrderByWeaningDateDesc(cattleId)
            .stream().map(WeaningResponse::from).toList();
    }

    @Transactional
    public WeaningResponse add(String cattleId, WeaningRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        WeaningRecord record = WeaningRecord.builder()
            .cattle(cattle)
            .weaningDate(req.weaningDate())
            .weaningWeightKg(req.weaningWeightKg())
            .method(req.method())
            .notes(req.notes())
            .build();
        return WeaningResponse.from(weaningRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        WeaningRecord record = weaningRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Weaning record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Weaning record not found for this cattle");
        weaningRepo.delete(record);
    }
}
