package zm.ac.unza.cattle.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.PlannerTask;

import java.time.LocalDate;

public record PlannerTaskRequest(
    @NotBlank String title,
    String description,
    @NotNull LocalDate dueDate,
    @NotNull PlannerTask.Priority priority,
    String cattleId,
    String cattleLabel
) {}
