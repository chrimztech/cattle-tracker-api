package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.sale.SaleRequest;
import zm.ac.unza.cattle.dto.sale.SaleResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.SaleRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.SaleRecordRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleRecordService {

    private final SaleRecordRepository saleRepo;
    private final CattleRepository cattleRepo;
    private final CattleService cattleService;

    public List<SaleResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        if (!cattleRepo.existsById(cattleId))
            throw new ResourceNotFoundException("Cattle not found: " + cattleId);
        return saleRepo.findByCattleIdOrderBySaleDateDesc(cattleId)
            .stream().map(SaleResponse::from).toList();
    }

    @Transactional
    public SaleResponse add(String cattleId, SaleRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepo.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + cattleId));
        SaleRecord record = SaleRecord.builder()
            .cattle(cattle)
            .saleDate(req.saleDate())
            .buyerName(req.buyerName())
            .buyerContact(req.buyerContact())
            .salePrice(req.salePrice())
            .paymentMethod(req.paymentMethod())
            .notes(req.notes())
            .build();
        return SaleResponse.from(saleRepo.save(record));
    }

    @Transactional
    public void delete(String cattleId, String recordId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        SaleRecord record = saleRepo.findById(recordId)
            .orElseThrow(() -> new ResourceNotFoundException("Sale record not found: " + recordId));
        if (!record.getCattle().getId().equals(cattleId))
            throw new ResourceNotFoundException("Sale record not found for this cattle");
        saleRepo.delete(record);
    }
}
