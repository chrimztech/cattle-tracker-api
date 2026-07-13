package zm.ac.unza.cattle.dto.breeding;

import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.BreedingRecord;

import java.time.LocalDate;

public record BreedingRequest(
    @NotNull LocalDate breedingDate,
    @NotNull BreedingRecord.Method method,
    LocalDate expectedCalvingDate,
    LocalDate actualCalvingDate,
    String sireId,
    String sireBreed,
    Integer offspringCount,
    Cattle.Gender offspringGender,
    BreedingRecord.Outcome outcome,
    String notes
) {}
