package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.deworming.DewormingRequest;
import zm.ac.unza.cattle.dto.deworming.DewormingResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.DewormingRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.DewormingRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DewormingRecordService {

    private final DewormingRecordRepository dewormingRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<DewormingResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return dewormingRepo.findByCattleIdOrderByDewormingDateDesc(cattleId)
            .stream().map(DewormingResponse::from).toList();
    }

    @Transactional
    public DewormingResponse add(String cattleId, DewormingRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        DewormingRecord record = DewormingRecord.builder()
            .cattle(cattle)
            .dewormingDate(req.dewormingDate())
            .product(req.product())
            .dosage(req.dosage())
            .performedBy(req.performedBy())
            .cost(req.cost())
            .nextDueDate(req.nextDueDate())
            .notes(req.notes())
            .build();
        return DewormingResponse.from(dewormingRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        DewormingRecord record = dewormingRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Deworming record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Deworming record not found for this cattle");
        dewormingRepo.delete(record);
    }
}
