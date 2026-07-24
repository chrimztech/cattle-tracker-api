package zm.ac.unza.cattle.dto.weaning;

import zm.ac.unza.cattle.entity.WeaningRecord;

import java.time.Instant;
import java.time.LocalDate;

public record WeaningResponse(
    String id,
    String cattleId,
    LocalDate weaningDate,
    Double weaningWeightKg,
    WeaningRecord.Method method,
    String notes,
    Instant createdAt
) {
    public static WeaningResponse from(WeaningRecord r) {
        return new WeaningResponse(
            r.getId(), r.getCattle().getId(), r.getWeaningDate(), r.getWeaningWeightKg(),
            r.getMethod(), r.getNotes(), r.getCreatedAt()
        );
    }
}
