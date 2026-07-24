package zm.ac.unza.cattle.dto.dipping;

import zm.ac.unza.cattle.entity.DippingRecord;

import java.time.Instant;
import java.time.LocalDate;

public record DippingResponse(
    String id,
    String cattleId,
    LocalDate dippingDate,
    String chemicalUsed,
    DippingRecord.Method method,
    String performedBy,
    Double cost,
    LocalDate nextDueDate,
    String notes,
    Instant createdAt
) {
    public static DippingResponse from(DippingRecord r) {
        return new DippingResponse(
            r.getId(), r.getCattle().getId(), r.getDippingDate(), r.getChemicalUsed(),
            r.getMethod(), r.getPerformedBy(), r.getCost(), r.getNextDueDate(),
            r.getNotes(), r.getCreatedAt()
        );
    }
}
