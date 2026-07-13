package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.weight.WeightRecordRequest;
import zm.ac.unza.cattle.dto.weight.WeightRecordResponse;
import zm.ac.unza.cattle.service.WeightRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/weight")
@RequiredArgsConstructor
public class WeightRecordController {

    private final WeightRecordService weightService;

    @GetMapping
    public List<WeightRecordResponse> list(@PathVariable String cattleId) {
        return weightService.list(cattleId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WeightRecordResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody WeightRecordRequest req
    ) {
        return weightService.add(cattleId, req);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String cattleId, @PathVariable String recordId) {
        weightService.delete(cattleId, recordId);
    }
}
