package zm.ac.unza.cattle.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.config.PublicApiUrlResolver;
import zm.ac.unza.cattle.dto.cattle.CattleResponse;
import zm.ac.unza.cattle.dto.farm.FarmRequest;
import zm.ac.unza.cattle.dto.farm.FarmResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.FarmService;

import java.util.List;

@RestController
@RequestMapping("/api/farms")
@RequiredArgsConstructor
public class FarmController {

    private final FarmService farmService;
    private final PublicApiUrlResolver publicApiUrlResolver;

    @GetMapping
    public List<FarmResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
        return farmService.list(principal.getId(), isAdmin(principal));
    }

    @GetMapping("/{id}")
    public FarmResponse get(@PathVariable String id, @AuthenticationPrincipal UserPrincipal principal) {
        return farmService.get(id, principal.getId(), isAdmin(principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FarmResponse create(
        @Valid @RequestBody FarmRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return farmService.create(req, principal.getId());
    }

    @PutMapping("/{id}")
    public FarmResponse update(
        @PathVariable String id,
        @Valid @RequestBody FarmRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return farmService.update(id, req, principal.getId(), isAdmin(principal));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, @AuthenticationPrincipal UserPrincipal principal) {
        farmService.delete(id, principal.getId(), isAdmin(principal));
    }

    @GetMapping("/{id}/cattle")
    public List<CattleResponse> cattle(
        @PathVariable String id,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        return farmService.getCattle(id, principal.getId(), isAdmin(principal), baseUrl(request));
    }

    private boolean isAdmin(UserPrincipal p) {
        return p.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private String baseUrl(HttpServletRequest request) {
        return publicApiUrlResolver.resolve(request);
    }
}
