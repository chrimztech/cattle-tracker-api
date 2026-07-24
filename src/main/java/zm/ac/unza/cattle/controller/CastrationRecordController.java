package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.castration.CastrationRequest;
import zm.ac.unza.cattle.dto.castration.CastrationResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.CastrationRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/castration")
@RequiredArgsConstructor
public class CastrationRecordController {

    private final CastrationRecordService castrationService;

    @GetMapping
    public List<CastrationResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return castrationService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CastrationResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody CastrationRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return castrationService.add(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        castrationService.delete(cattleId, recordId, principal);
    }
}
