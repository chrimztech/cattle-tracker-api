package zm.ac.unza.cattle.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import zm.ac.unza.cattle.config.PublicApiUrlResolver;
import zm.ac.unza.cattle.dto.detection.DetectionLogResponse;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.DetectionService;
import zm.ac.unza.cattle.service.FileStorageService;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/detect")
@RequiredArgsConstructor
public class DetectionController {

    private final DetectionService detectionService;
    private final FileStorageService fileStorage;
    private final PublicApiUrlResolver publicApiUrlResolver;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> detect(
        @RequestPart(value = "image", required = false) MultipartFile image,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        String userId = principal != null ? principal.getId() : null;
        return detectionService.detect(image, userId, publicApiUrlResolver.resolve(request));
    }

    @GetMapping("/history")
    public Page<DetectionLogResponse> history(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @AuthenticationPrincipal UserPrincipal principal,
        HttpServletRequest request
    ) {
        return detectionService.listHistory(
            PageRequest.of(page, Math.min(size, 100)),
            publicApiUrlResolver.resolve(request),
            principal
        );
    }

    @GetMapping("/images/{filename}")
    public ResponseEntity<byte[]> getImage(@PathVariable String filename) throws IOException {
        byte[] data = fileStorage.load(filename);
        return ResponseEntity.ok()
            .contentType(MediaType.IMAGE_JPEG)
            .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic().immutable())
            .body(data);
    }
}
