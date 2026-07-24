package zm.ac.unza.cattle.dto.castration;

import zm.ac.unza.cattle.entity.CastrationRecord;

import java.time.Instant;
import java.time.LocalDate;

public record CastrationResponse(
    String id,
    String cattleId,
    LocalDate castrationDate,
    CastrationRecord.Method method,
    String performedBy,
    Double cost,
    String notes,
    Instant createdAt
) {
    public static CastrationResponse from(CastrationRecord r) {
        return new CastrationResponse(
            r.getId(), r.getCattle().getId(), r.getCastrationDate(), r.getMethod(),
            r.getPerformedBy(), r.getCost(), r.getNotes(), r.getCreatedAt()
        );
    }
}
