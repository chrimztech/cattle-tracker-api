package zm.ac.unza.cattle.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.health.HealthRecordResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.HealthRecordService;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HerdHealthController {

    private final HealthRecordService healthRecordService;

    @GetMapping
    public Page<HealthRecordResponse> listAll(
        @RequestParam(required = false) String type,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "50") int size,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return healthRecordService.listAll(type, page, size, principal);
    }
}
