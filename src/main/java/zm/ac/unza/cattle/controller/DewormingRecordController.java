package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.deworming.DewormingRequest;
import zm.ac.unza.cattle.dto.deworming.DewormingResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.DewormingRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/deworming")
@RequiredArgsConstructor
public class DewormingRecordController {

    private final DewormingRecordService dewormingService;

    @GetMapping
    public List<DewormingResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return dewormingService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DewormingResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody DewormingRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return dewormingService.add(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        dewormingService.delete(cattleId, recordId, principal);
    }
}
