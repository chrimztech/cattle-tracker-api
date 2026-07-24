package zm.ac.unza.cattle.dto.deworming;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record DewormingRequest(
    @NotNull LocalDate dewormingDate,
    @NotBlank String product,
    String dosage,
    String performedBy,
    Double cost,
    LocalDate nextDueDate,
    String notes
) {}
