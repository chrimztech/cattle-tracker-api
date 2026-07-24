package zm.ac.unza.cattle.dto.dehorning;

import zm.ac.unza.cattle.entity.DehorningRecord;

import java.time.Instant;
import java.time.LocalDate;

public record DehorningResponse(
    String id,
    String cattleId,
    LocalDate dehorningDate,
    DehorningRecord.Method method,
    String performedBy,
    Double cost,
    String notes,
    Instant createdAt
) {
    public static DehorningResponse from(DehorningRecord r) {
        return new DehorningResponse(
            r.getId(), r.getCattle().getId(), r.getDehorningDate(), r.getMethod(),
            r.getPerformedBy(), r.getCost(), r.getNotes(), r.getCreatedAt()
        );
    }
}
