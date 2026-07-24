package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.weaning.WeaningRequest;
import zm.ac.unza.cattle.dto.weaning.WeaningResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.WeaningRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/weaning")
@RequiredArgsConstructor
public class WeaningRecordController {

    private final WeaningRecordService weaningService;

    @GetMapping
    public List<WeaningResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return weaningService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WeaningResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody WeaningRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return weaningService.add(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        weaningService.delete(cattleId, recordId, principal);
    }
}
