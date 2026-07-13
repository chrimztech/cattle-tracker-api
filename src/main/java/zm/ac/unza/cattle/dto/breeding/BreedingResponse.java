package zm.ac.unza.cattle.dto.breeding;

import zm.ac.unza.cattle.entity.BreedingRecord;
import zm.ac.unza.cattle.entity.Cattle;

import java.time.Instant;
import java.time.LocalDate;

public record BreedingResponse(
    String id,
    String cattleId,
    LocalDate breedingDate,
    BreedingRecord.Method method,
    LocalDate expectedCalvingDate,
    LocalDate actualCalvingDate,
    String sireId,
    String sireBreed,
    Integer offspringCount,
    Cattle.Gender offspringGender,
    BreedingRecord.Outcome outcome,
    String notes,
    Instant createdAt
) {
    public static BreedingResponse from(BreedingRecord r) {
        return new BreedingResponse(
            r.getId(), r.getCattle().getId(),
            r.getBreedingDate(), r.getMethod(),
            r.getExpectedCalvingDate(), r.getActualCalvingDate(),
            r.getSireId(), r.getSireBreed(), r.getOffspringCount(), r.getOffspringGender(),
            r.getOutcome(), r.getNotes(), r.getCreatedAt()
        );
    }
}
