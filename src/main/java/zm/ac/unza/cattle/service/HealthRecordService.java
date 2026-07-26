package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.health.HealthRecordRequest;
import zm.ac.unza.cattle.dto.health.HealthRecordResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.HealthRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.HealthRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HealthRecordService {

    private final HealthRecordRepository healthRecordRepository;
    private final CattleRepository cattleRepository;
    private final CattleService cattleService;

    public List<HealthRecordResponse> listForCattle(String cattleId, UserPrincipal principal) {
        ensureCattleExists(cattleId);
        return healthRecordRepository.findByCattleIdOrderByDateDesc(cattleId)
            .stream().map(HealthRecordResponse::from).toList();
    }

    @Transactional
    public HealthRecordResponse create(String cattleId, HealthRecordRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepository.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        HealthRecord record = HealthRecord.builder()
            .cattle(cattle)
            .date(req.date())
            .type(req.type())
            .description(req.description())
            .veterinarian(req.veterinarian())
            .notes(req.notes())
            .build();
        return HealthRecordResponse.from(healthRecordRepository.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        ensureCattleExists(cattleId);
        HealthRecord record = healthRecordRepository.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Health record not found"));
        if (!record.getCattle().getId().equals(cattleId)) {
            throw new ResourceNotFoundException("Health record not found for this cattle");
        }
        healthRecordRepository.delete(record);
    }

    /** Read access is open to any authenticated user, same as admin's view. */
    @Transactional(readOnly = true)
    public Page<HealthRecordResponse> listAll(String type, int page, int size, UserPrincipal principal) {
        PageRequest pr = PageRequest.of(page, size);
        if (type != null && !type.isBlank()) {
            try {
                HealthRecord.RecordType rt = HealthRecord.RecordType.valueOf(type.toUpperCase());
                return healthRecordRepository.findAllByTypeOrderByCreatedAtDesc(rt, pr)
                    .map(HealthRecordResponse::from);
            } catch (IllegalArgumentException ignored) {}
        }
        return healthRecordRepository.findAllByOrderByCreatedAtDesc(pr).map(HealthRecordResponse::from);
    }

    private void ensureCattleExists(String cattleId) {
        if (!cattleRepository.existsById(cattleId)) {
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        }
    }
}
