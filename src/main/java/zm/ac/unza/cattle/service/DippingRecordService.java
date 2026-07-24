package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.dipping.DippingRequest;
import zm.ac.unza.cattle.dto.dipping.DippingResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.DippingRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.DippingRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DippingRecordService {

    private final DippingRecordRepository dippingRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<DippingResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return dippingRepo.findByCattleIdOrderByDippingDateDesc(cattleId)
            .stream().map(DippingResponse::from).toList();
    }

    @Transactional
    public DippingResponse add(String cattleId, DippingRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        DippingRecord record = DippingRecord.builder()
            .cattle(cattle)
            .dippingDate(req.dippingDate())
            .chemicalUsed(req.chemicalUsed())
            .method(req.method())
            .performedBy(req.performedBy())
            .cost(req.cost())
            .nextDueDate(req.nextDueDate())
            .notes(req.notes())
            .build();
        return DippingResponse.from(dippingRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        DippingRecord record = dippingRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Dipping record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Dipping record not found for this cattle");
        dippingRepo.delete(record);
    }
}
