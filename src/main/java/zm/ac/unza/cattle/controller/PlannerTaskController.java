package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.task.PlannerTaskRequest;
import zm.ac.unza.cattle.dto.task.PlannerTaskResponse;
import zm.ac.unza.cattle.dto.task.PlannerTaskStatusRequest;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.PlannerTaskService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class PlannerTaskController {

    private final PlannerTaskService plannerTaskService;

    @GetMapping
    public List<PlannerTaskResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
        return plannerTaskService.list(principal.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlannerTaskResponse create(
        @Valid @RequestBody PlannerTaskRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return plannerTaskService.create(principal.getId(), req);
    }

    @PatchMapping("/{id}/status")
    public PlannerTaskResponse setStatus(
        @PathVariable String id,
        @Valid @RequestBody PlannerTaskStatusRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return plannerTaskService.setStatus(id, principal.getId(), req.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String id,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        plannerTaskService.delete(id, principal.getId());
    }

    @GetMapping("/count/open")
    public Map<String, Long> countOpen(@AuthenticationPrincipal UserPrincipal principal) {
        return Map.of("count", plannerTaskService.countOpen(principal.getId()));
    }
}
