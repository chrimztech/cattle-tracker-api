package zm.ac.unza.cattle.dto.deworming;

import zm.ac.unza.cattle.entity.DewormingRecord;

import java.time.Instant;
import java.time.LocalDate;

public record DewormingResponse(
    String id,
    String cattleId,
    LocalDate dewormingDate,
    String product,
    String dosage,
    String performedBy,
    Double cost,
    LocalDate nextDueDate,
    String notes,
    Instant createdAt
) {
    public static DewormingResponse from(DewormingRecord r) {
        return new DewormingResponse(
            r.getId(), r.getCattle().getId(), r.getDewormingDate(), r.getProduct(),
            r.getDosage(), r.getPerformedBy(), r.getCost(), r.getNextDueDate(),
            r.getNotes(), r.getCreatedAt()
        );
    }
}
