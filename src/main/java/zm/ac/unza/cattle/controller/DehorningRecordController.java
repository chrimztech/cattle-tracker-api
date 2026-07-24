package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.dehorning.DehorningRequest;
import zm.ac.unza.cattle.dto.dehorning.DehorningResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.DehorningRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/dehorning")
@RequiredArgsConstructor
public class DehorningRecordController {

    private final DehorningRecordService dehorningService;

    @GetMapping
    public List<DehorningResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return dehorningService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DehorningResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody DehorningRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return dehorningService.add(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        dehorningService.delete(cattleId, recordId, principal);
    }
}
