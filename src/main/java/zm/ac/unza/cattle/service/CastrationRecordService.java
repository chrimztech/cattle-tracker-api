package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.castration.CastrationRequest;
import zm.ac.unza.cattle.dto.castration.CastrationResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.CastrationRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.CastrationRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CastrationRecordService {

    private final CastrationRecordRepository castrationRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<CastrationResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return castrationRepo.findByCattleIdOrderByCastrationDateDesc(cattleId)
            .stream().map(CastrationResponse::from).toList();
    }

    @Transactional
    public CastrationResponse add(String cattleId, CastrationRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        CastrationRecord record = CastrationRecord.builder()
            .cattle(cattle)
            .castrationDate(req.castrationDate())
            .method(req.method())
            .performedBy(req.performedBy())
            .cost(req.cost())
            .notes(req.notes())
            .build();
        return CastrationResponse.from(castrationRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        CastrationRecord record = castrationRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Castration record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Castration record not found for this cattle");
        castrationRepo.delete(record);
    }
}
