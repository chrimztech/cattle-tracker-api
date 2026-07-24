package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.deathculling.DeathCullingRequest;
import zm.ac.unza.cattle.dto.deathculling.DeathCullingResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.DeathCullingRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/death-culling")
@RequiredArgsConstructor
public class DeathCullingRecordController {

    private final DeathCullingRecordService deathCullingService;

    @GetMapping
    public List<DeathCullingResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return deathCullingService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeathCullingResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody DeathCullingRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return deathCullingService.add(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        deathCullingService.delete(cattleId, recordId, principal);
    }
}
