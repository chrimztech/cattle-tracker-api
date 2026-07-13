package zm.ac.unza.cattle.dto.weight;

import zm.ac.unza.cattle.entity.WeightRecord;

import java.time.Instant;
import java.time.LocalDate;

public record WeightRecordResponse(
    String id,
    double weightKg,
    LocalDate recordedOn,
    String notes,
    Instant createdAt
) {
    public static WeightRecordResponse from(WeightRecord r) {
        return new WeightRecordResponse(r.getId(), r.getWeightKg(), r.getRecordedOn(), r.getNotes(), r.getCreatedAt());
    }
}
