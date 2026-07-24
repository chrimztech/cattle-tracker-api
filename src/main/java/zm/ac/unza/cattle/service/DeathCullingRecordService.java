package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.deathculling.DeathCullingRequest;
import zm.ac.unza.cattle.dto.deathculling.DeathCullingResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.DeathCullingRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.DeathCullingRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeathCullingRecordService {

    private final DeathCullingRecordRepository deathCullingRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<DeathCullingResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return deathCullingRepo.findByCattleIdOrderByEventDateDesc(cattleId)
            .stream().map(DeathCullingResponse::from).toList();
    }

    @Transactional
    public DeathCullingResponse add(String cattleId, DeathCullingRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        DeathCullingRecord record = DeathCullingRecord.builder()
            .cattle(cattle)
            .eventDate(req.eventDate())
            .type(req.type())
            .cause(req.cause())
            .notes(req.notes())
            .build();
        return DeathCullingResponse.from(deathCullingRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        DeathCullingRecord record = deathCullingRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Death/culling record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Death/culling record not found for this cattle");
        deathCullingRepo.delete(record);
    }
}
