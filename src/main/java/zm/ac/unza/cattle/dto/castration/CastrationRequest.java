package zm.ac.unza.cattle.dto.castration;

import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.CastrationRecord;

import java.time.LocalDate;

public record CastrationRequest(
    @NotNull LocalDate castrationDate,
    @NotNull CastrationRecord.Method method,
    String performedBy,
    Double cost,
    String notes
) {}
