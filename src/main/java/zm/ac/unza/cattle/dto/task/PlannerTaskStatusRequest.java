package zm.ac.unza.cattle.dto.task;

import jakarta.validation.constraints.NotNull;
import zm.ac.unza.cattle.entity.PlannerTask;

public record PlannerTaskStatusRequest(@NotNull PlannerTask.Status status) {}
