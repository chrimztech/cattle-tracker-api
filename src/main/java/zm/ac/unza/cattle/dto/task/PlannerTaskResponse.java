package zm.ac.unza.cattle.dto.task;

import zm.ac.unza.cattle.entity.PlannerTask;

import java.time.Instant;
import java.time.LocalDate;

public record PlannerTaskResponse(
    String id,
    String userId,
    String title,
    String description,
    LocalDate dueDate,
    PlannerTask.Priority priority,
    PlannerTask.Status status,
    String cattleId,
    String cattleLabel,
    Instant createdAt
) {
    public static PlannerTaskResponse from(PlannerTask t) {
        return new PlannerTaskResponse(
            t.getId(),
            t.getUser().getId(),
            t.getTitle(),
            t.getDescription() != null ? t.getDescription() : "",
            t.getDueDate(),
            t.getPriority(),
            t.getStatus(),
            t.getCattleId(),
            t.getCattleLabel(),
            t.getCreatedAt()
        );
    }
}
