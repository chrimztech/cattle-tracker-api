package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.health.HealthRecordRequest;
import zm.ac.unza.cattle.dto.health.HealthRecordResponse;
import zm.ac.unza.cattle.service.HealthRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/health")
@RequiredArgsConstructor
public class HealthRecordController {

    private final HealthRecordService healthRecordService;

    @GetMapping
    public List<HealthRecordResponse> list(@PathVariable String cattleId) {
        return healthRecordService.listForCattle(cattleId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HealthRecordResponse create(
        @PathVariable String cattleId,
        @Valid @RequestBody HealthRecordRequest req
    ) {
        return healthRecordService.create(cattleId, req);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String cattleId, @PathVariable String recordId) {
        healthRecordService.delete(cattleId, recordId);
    }
}
