package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.breeding.BreedingRequest;
import zm.ac.unza.cattle.dto.breeding.BreedingResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.BreedingService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/breeding")
@RequiredArgsConstructor
public class BreedingController {

    private final BreedingService breedingService;

    @GetMapping
    public List<BreedingResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return breedingService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BreedingResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody BreedingRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return breedingService.add(cattleId, req, principal);
    }

    @PutMapping("/{id}")
    public BreedingResponse update(
        @PathVariable String cattleId,
        @PathVariable String id,
        @Valid @RequestBody BreedingRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return breedingService.update(id, req, principal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String id,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        breedingService.delete(id, principal);
    }
}
