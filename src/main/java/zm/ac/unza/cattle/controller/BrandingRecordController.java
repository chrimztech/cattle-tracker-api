package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.branding.BrandingRequest;
import zm.ac.unza.cattle.dto.branding.BrandingResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.BrandingRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/branding")
@RequiredArgsConstructor
public class BrandingRecordController {

    private final BrandingRecordService brandingService;

    @GetMapping
    public List<BrandingResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return brandingService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BrandingResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody BrandingRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return brandingService.add(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        brandingService.delete(cattleId, recordId, principal);
    }
}
