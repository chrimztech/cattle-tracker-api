package zm.ac.unza.cattle.dto.health;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.HealthRecord;

import java.time.LocalDate;

public record HealthRecordRequest(
    @NotNull LocalDate date,
    @NotNull HealthRecord.RecordType type,
    @NotBlank String description,
    String veterinarian,
    String notes
) {}
