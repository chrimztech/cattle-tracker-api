package zm.ac.unza.cattle.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.sale.SaleRequest;
import zm.ac.unza.cattle.dto.sale.SaleResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.SaleRecordService;

import java.util.List;

@RestController
@RequestMapping("/api/cattle/{cattleId}/sales")
@RequiredArgsConstructor
public class SaleRecordController {

    private final SaleRecordService saleService;

    @GetMapping
    public List<SaleResponse> list(
        @PathVariable String cattleId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return saleService.list(cattleId, principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse add(
        @PathVariable String cattleId,
        @Valid @RequestBody SaleRequest req,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        return saleService.add(cattleId, req, principal);
    }

    @DeleteMapping("/{recordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        @PathVariable String cattleId,
        @PathVariable String recordId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        saleService.delete(cattleId, recordId, principal);
    }
}
