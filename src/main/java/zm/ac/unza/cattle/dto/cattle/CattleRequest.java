package zm.ac.unza.cattle.dto.cattle;

import jakarta.validation.constraints.*;
import zm.ac.unza.cattle.entity.Cattle;

import java.time.LocalDate;

public record CattleRequest(
    @NotBlank String cattleId,
    @NotBlank String owner,
    @NotNull LocalDate dateOfBirth,
    @NotNull Cattle.Gender gender,
    @NotBlank String color,
    @NotNull @Positive Double weightKg,
    @NotBlank String breed,
    @NotNull Cattle.HornStatus hornStatus,
    String farmLocation,
    String notes,
    String farmId
) {}
