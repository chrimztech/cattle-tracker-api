package zm.ac.unza.cattle.dto.dipping;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.DippingRecord;

import java.time.LocalDate;

public record DippingRequest(
    @NotNull LocalDate dippingDate,
    @NotBlank String chemicalUsed,
    @NotNull DippingRecord.Method method,
    String performedBy,
    Double cost,
    LocalDate nextDueDate,
    String notes
) {}
