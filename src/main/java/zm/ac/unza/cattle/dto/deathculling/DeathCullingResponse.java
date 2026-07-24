package zm.ac.unza.cattle.dto.deathculling;

import zm.ac.unza.cattle.entity.DeathCullingRecord;

import java.time.Instant;
import java.time.LocalDate;

public record DeathCullingResponse(
    String id,
    String cattleId,
    LocalDate eventDate,
    DeathCullingRecord.EventType type,
    String cause,
    String notes,
    Instant createdAt
) {
    public static DeathCullingResponse from(DeathCullingRecord r) {
        return new DeathCullingResponse(
            r.getId(), r.getCattle().getId(), r.getEventDate(), r.getType(),
            r.getCause(), r.getNotes(), r.getCreatedAt()
        );
    }
}
