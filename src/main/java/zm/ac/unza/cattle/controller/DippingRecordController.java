package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.dipping.DippingRequest;
import zm.ac.unza.cattle.dto.dipping.DippingResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.DippingRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/dipping")
@RequiredArgsConstructor
public class DippingRecordController {

    private final DippingRecordService dippingService;

    @GetMapping
    public List<DippingResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return dippingService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DippingResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody DippingRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return dippingService.add(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        dippingService.delete(cattleId, recordId, principal);
    }
}
