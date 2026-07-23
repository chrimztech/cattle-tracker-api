package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.health.HealthRecordRequest;
import zm.ac.unza.cattle.dto.health.HealthRecordResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.HealthRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/health")
@RequiredArgsConstructor
public class HealthRecordController {

    private final HealthRecordService healthRecordService;

    @GetMapping
    public List<HealthRecordResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return healthRecordService.listForCattle(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HealthRecordResponse create(
        @PathVariable String cattleId,
        @Valid @RequestBody HealthRecordRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return healthRecordService.create(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        healthRecordService.delete(cattleId, recordId, principal);
    }
}
