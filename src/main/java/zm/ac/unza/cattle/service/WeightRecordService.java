package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.weight.WeightRecordRequest;
import zm.ac.unza.cattle.dto.weight.WeightRecordResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.WeightRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.WeightRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeightRecordService {

    private final WeightRecordRepository weightRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<WeightRecordResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return weightRepo.findByCattleIdOrderByRecordedOnAsc(cattleId)
            .stream().map(WeightRecordResponse::from).toList();
    }

    @Transactional
    public WeightRecordResponse add(String cattleId, WeightRecordRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        WeightRecord record = WeightRecord.builder()
            .cattle(cattle)
            .weightKg(req.weightKg())
            .recordedOn(req.recordedOn())
            .notes(req.notes())
            .build();
        return WeightRecordResponse.from(weightRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        WeightRecord record = weightRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Weight record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Weight record not found for this cattle");
        weightRepo.delete(record);
    }
}
