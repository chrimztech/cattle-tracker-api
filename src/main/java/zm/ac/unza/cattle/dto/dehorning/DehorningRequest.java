package zm.ac.unza.cattle.dto.dehorning;

import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.DehorningRecord;

import java.time.LocalDate;

public record DehorningRequest(
    @NotNull LocalDate dehorningDate,
    @NotNull DehorningRecord.Method method,
    String performedBy,
    Double cost,
    String notes
) {}
