package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.breeding.BreedingRequest;
import zm.ac.unza.cattle.dto.breeding.BreedingResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.BreedingRecord;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.BreedingRecordRepository;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BreedingService {

    private final BreedingRecordRepository repository;
    private final CattleRepository cattleRepository;
    private final CattleService cattleService;

    @Transactional(readOnly = true)
    public List<BreedingResponse> list(String cattleId, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        return repository.findByCattleIdOrderByBreedingDateDesc(cattleId)
            .stream().map(BreedingResponse::from).toList();
    }

    @Transactional
    public BreedingResponse add(String cattleId, BreedingRequest req, UserPrincipal principal) {
        cattleService.assertCattleAccess(cattleId, principal);
        Cattle cattle = cattleRepository.findById(cattleId)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found"));
        BreedingRecord record = BreedingRecord.builder()
            .cattle(cattle).breedingDate(req.breedingDate()).method(req.method())
            .expectedCalvingDate(req.expectedCalvingDate())
            .actualCalvingDate(req.actualCalvingDate())
            .sireId(req.sireId()).sireBreed(req.sireBreed())
            .offspringCount(req.offspringCount()).offspringGender(req.offspringGender())
            .outcome(req.outcome() != null ? req.outcome() : BreedingRecord.Outcome.PENDING)
            .notes(req.notes()).build();
        return BreedingResponse.from(repository.save(record));
    }

    @Transactional
    public BreedingResponse update(String id, BreedingRequest req, UserPrincipal principal) {
        BreedingRecord record = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Breeding record not found"));
        cattleService.assertCattleAccess(record.getCattle().getId(), principal);
        record.setBreedingDate(req.breedingDate());
        record.setMethod(req.method());
        record.setExpectedCalvingDate(req.expectedCalvingDate());
        record.setActualCalvingDate(req.actualCalvingDate());
        record.setSireId(req.sireId());
        record.setSireBreed(req.sireBreed());
        record.setOffspringCount(req.offspringCount());
        record.setOffspringGender(req.offspringGender());
        if (req.outcome() != null) record.setOutcome(req.outcome());
        record.setNotes(req.notes());
        return BreedingResponse.from(repository.save(record));
    }

    @Transactional
    public void delete(String id, UserPrincipal principal) {
        BreedingRecord record = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Breeding record not found"));
        cattleService.assertCattleAccess(record.getCattle().getId(), principal);
        repository.deleteById(id);
    }
}
