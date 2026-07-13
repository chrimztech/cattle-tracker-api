package zm.ac.unza.cattle.dto.health;

import zm.ac.unza.cattle.entity.HealthRecord;

import java.time.Instant;
import java.time.LocalDate;

public record HealthRecordResponse(
    String id,
    String cattleId,
    String cattleCattleId,
    LocalDate date,
    HealthRecord.RecordType type,
    String description,
    String veterinarian,
    String notes,
    Instant createdAt
) {
    public static HealthRecordResponse from(HealthRecord h) {
        return new HealthRecordResponse(
            h.getId(),
            h.getCattle().getId(),
            h.getCattle().getCattleId(),
            h.getDate(),
            h.getType(),
            h.getDescription(),
            h.getVeterinarian(),
            h.getNotes(),
            h.getCreatedAt()
        );
    }
}
