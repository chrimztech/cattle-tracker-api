package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.dehorning.DehorningRequest;
import zm.ac.unza.cattle.dto.dehorning.DehorningResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.DehorningRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.DehorningRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DehorningRecordService {

    private final DehorningRecordRepository dehorningRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<DehorningResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return dehorningRepo.findByCattleIdOrderByDehorningDateDesc(cattleId)
            .stream().map(DehorningResponse::from).toList();
    }

    @Transactional
    public DehorningResponse add(String cattleId, DehorningRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        DehorningRecord record = DehorningRecord.builder()
            .cattle(cattle)
            .dehorningDate(req.dehorningDate())
            .method(req.method())
            .performedBy(req.performedBy())
            .cost(req.cost())
            .notes(req.notes())
            .build();
        return DehorningResponse.from(dehorningRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        DehorningRecord record = dehorningRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Dehorning record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Dehorning record not found for this cattle");
        dehorningRepo.delete(record);
    }
}
