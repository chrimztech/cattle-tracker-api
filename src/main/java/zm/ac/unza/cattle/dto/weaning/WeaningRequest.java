package zm.ac.unza.cattle.dto.weaning;

import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.WeaningRecord;

import java.time.LocalDate;

public record WeaningRequest(
    @NotNull LocalDate weaningDate,
    Double weaningWeightKg,
    WeaningRecord.Method method,
    String notes
) {}
