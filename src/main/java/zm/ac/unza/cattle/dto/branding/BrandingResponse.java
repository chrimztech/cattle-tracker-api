package zm.ac.unza.cattle.dto.branding;

import zm.ac.unza.cattle.entity.BrandingRecord;

import java.time.Instant;
import java.time.LocalDate;

public record BrandingResponse(
    String id,
    String cattleId,
    LocalDate brandingDate,
    BrandingRecord.Method method,
    String identifierCode,
    String performedBy,
    String notes,
    Instant createdAt
) {
    public static BrandingResponse from(BrandingRecord r) {
        return new BrandingResponse(
            r.getId(), r.getCattle().getId(), r.getBrandingDate(), r.getMethod(),
            r.getIdentifierCode(), r.getPerformedBy(), r.getNotes(), r.getCreatedAt()
        );
    }
}
