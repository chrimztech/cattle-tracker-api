package zm.ac.unza.cattle.dto.deathculling;

import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.DeathCullingRecord;

import java.time.LocalDate;

public record DeathCullingRequest(
    @NotNull LocalDate eventDate,
    @NotNull DeathCullingRecord.EventType type,
    String cause,
    String notes
) {}
