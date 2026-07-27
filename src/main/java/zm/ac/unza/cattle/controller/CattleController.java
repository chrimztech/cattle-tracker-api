package zm.ac.unza.cattle.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import zm.ac.unza.cattle.config.PublicApiUrlResolver;
import zm.ac.unza.cattle.dto.cattle.CattleRequest;
import zm.ac.unza.cattle.dto.cattle.CattleResponse;
import zm.ac.unza.cattle.entity.CattleImage;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.CattleService;
import zm.ac.unza.cattle.service.FileStorageService;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/cattle")
@RequiredArgsConstructor
public class CattleController {

    private final CattleService cattleService;
    private final FileStorageService fileStorage;
    private final PublicApiUrlResolver publicApiUrlResolver;

    @GetMapping
    public Page<CattleResponse> list(
        @RequestParam(defaultValue = "") String search,
        @RequestParam(defaultValue = "") String breed,
        @RequestParam(defaultValue = "") String gender,
        @RequestParam(defaultValue = "") String location,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        return cattleService.list(
            search,
            breed,
            gender,
            location,
            page,
            size,
            baseUrl(request),
            principal
        );
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<CattleResponse> bulkCreate(
        @RequestBody List<@Valid CattleRequest> requests,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        return cattleService.bulkCreate(requests, principal.getId(), baseUrl(request));
    }

    @GetMapping("/{id}")
    public CattleResponse get(
        @PathVariable String id,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        return cattleService.get(id, baseUrl(request), principal);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CattleResponse create(
        @Valid @RequestBody CattleRequest req,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        return cattleService.create(req, principal.getId(), principal, baseUrl(request));
    }

    @PutMapping("/{id}")
    public CattleResponse update(
        @PathVariable String id,
        @Valid @RequestBody CattleRequest req,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        return cattleService.update(id, req, principal, baseUrl(request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, @AuthenticationPrincipal UserPrincipal principal) {
        cattleService.delete(id, principal);
    }

    @PostMapping("/{id}/images")
    public List<CattleResponse.ImageRef> addImages(
        @PathVariable String id,
        @RequestParam("files") List<MultipartFile> files,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        return cattleService.addImages(id, files, principal, baseUrl(request));
    }

    @GetMapping("/{cattleId}/images/{imageId}")
    public ResponseEntity<byte[]> getImage(
        @PathVariable String cattleId,
        @PathVariable String imageId
    ) throws IOException {
        CattleImage img = cattleService.getImage(cattleId, imageId);
        byte[] data = fileStorage.load(img.getFilename());
        String ct = img.getContentType() != null ? img.getContentType() : "image/jpeg";
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(ct))
            .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic().immutable())
            .body(data);
    }

    @DeleteMapping("/{cattleId}/images/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(
        @PathVariable String cattleId,
        @PathVariable String imageId,
        @AuthenticationPrincipal UserPrincipal principal
    ) {
        cattleService.deleteImage(cattleId, imageId, principal);
    }

    private String baseUrl(HttpServletRequest request) {
        return publicApiUrlResolver.resolve(request);
    }
}
