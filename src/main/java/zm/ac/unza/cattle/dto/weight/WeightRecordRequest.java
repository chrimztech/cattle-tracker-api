package zm.ac.unza.cattle.dto.weight;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record WeightRecordRequest(
    @NotNull @Positive Double weightKg,
    @NotNull LocalDate recordedOn,
    String notes
) {}
