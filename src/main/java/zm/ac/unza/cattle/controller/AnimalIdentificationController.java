package zm.ac.unza.cattle.controller;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import zm.ac.unza.cattle.dto.ai.AiEmbeddingResponse;
import zm.ac.unza.cattle.dto.ai.IdentifyAnimalResponse;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.CattleImage;
import zm.ac.unza.cattle.entity.RecognitionEvent;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.CattleEmbeddingJdbcRepository;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.RecognitionEventRepository;
import zm.ac.unza.cattle.security.UserPrincipal;
import zm.ac.unza.cattle.service.AiServiceClient;
import zm.ac.unza.cattle.service.AnimalEmbeddingService;
import zm.ac.unza.cattle.service.FileStorageService;
import zm.ac.unza.cattle.service.RecognitionDecisionService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/animals")
@RequiredArgsConstructor
public class AnimalIdentificationController {

    private final AiServiceClient aiServiceClient;
    private final AnimalEmbeddingService embeddingService;
    private final RecognitionDecisionService decisionService;
    private final CattleRepository cattleRepository;
    private final CattleEmbeddingJdbcRepository embeddingRepo;
    private final RecognitionEventRepository eventRepository;
    private final FileStorageService fileStorage;

    /**
     * Identify a cattle from a photo using embedding similarity search.
     * POST /api/animals/identify  (multipart, field name: "file")
     */
    @Transactional
    @PostMapping(value = "/identify", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<IdentifyAnimalResponse> identify(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal) {

        AiEmbeddingResponse embResp = aiServiceClient.extractEmbedding(file);
        if (embResp == null || embResp.embedding() == null || embResp.embedding().isEmpty()) {
            return ResponseEntity.status(503).build();
        }

        double[] query = embResp.embedding().stream().mapToDouble(Double::doubleValue).toArray();
        List<AnimalEmbeddingService.ScoredMatch> matches = embeddingService.findNearest(query, 5);

        if (matches.isEmpty()) {
            saveEvent(principal, null, null, null, 0.0, "UNKNOWN_OR_UNCERTAIN", "[]");
            return ResponseEntity.ok(new IdentifyAnimalResponse(
                "UNKNOWN_OR_UNCERTAIN", 0.0, null, null, null, null, null, null, List.of()
            ));
        }

        AnimalEmbeddingService.ScoredMatch best = matches.get(0);
        String status = decisionService.decide(best.similarity());

        Cattle matched = "UNKNOWN_OR_UNCERTAIN".equals(status) ? null
            : cattleRepository.findById(best.cattleId()).orElse(null);

        // Embedding exists but cattle profile was deleted — treat as uncertain
        if (matched == null && !"UNKNOWN_OR_UNCERTAIN".equals(status)) {
            status = "UNKNOWN_OR_UNCERTAIN";
        }

        List<IdentifyAnimalResponse.TopMatch> topMatches = matches.stream().map(m -> {
            Cattle c = cattleRepository.findById(m.cattleId()).orElse(null);
            String tag = c != null ? c.getCattleId() : null;
            return new IdentifyAnimalResponse.TopMatch(m.cattleId(), tag, m.similarity());
        }).toList();

        String storedFilename = storeQueryImage(file);
        String topMatchesJson = toJson(topMatches);

        saveEvent(principal, storedFilename,
            matched != null ? matched.getId() : null,
            matched != null ? matched.getCattleId() : null,
            best.similarity(), status, topMatchesJson);

        return ResponseEntity.ok(new IdentifyAnimalResponse(
            status,
            best.similarity(),
            matched != null ? matched.getId() : null,
            matched != null ? matched.getCattleId() : null,
            matched != null ? matched.getBreed() : null,
            matched != null ? matched.getGender().name() : null,
            matched != null ? matched.getColor() : null,
            matched != null && matched.getFarm() != null ? matched.getFarm().getName() : null,
            topMatches
        ));
    }

    /**
     * Process all images for a cattle, extract embeddings, and set AI_ACTIVE.
     * POST /api/animals/{id}/activate-ai
     */
    @Transactional
    @PostMapping("/{id}/activate-ai")
    public ResponseEntity<Map<String, Object>> activateAi(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {

        Cattle cattle = cattleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + id));

        if (cattle.getImages().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "No images found. Upload images before activating AI.",
                "aiStatus", cattle.getAiStatus()
            ));
        }

        cattle.setAiStatus("PROCESSING_IMAGES");
        cattleRepository.save(cattle);

        embeddingService.deleteForCattle(id);

        int processed = 0;
        for (CattleImage img : cattle.getImages()) {
            try {
                byte[] data = fileStorage.load(img.getFilename());
                String ct = img.getContentType() != null ? img.getContentType() : "image/jpeg";
                boolean ok = embeddingService.saveEmbeddingForImageData(
                    id, img.getId(), data, img.getFilename(), ct);
                if (ok) processed++;
            } catch (Exception e) {
                log.warn("Failed to process image {} for cattle {}: {}", img.getId(), id, e.getMessage());
            }
        }

        String newStatus = processed > 0 ? "AI_ACTIVE" : "AI_REVIEW_REQUIRED";
        cattle.setAiStatus(newStatus);
        cattleRepository.save(cattle);

        return ResponseEntity.ok(Map.of(
            "message", processed + " of " + cattle.getImages().size() + " images processed",
            "aiStatus", newStatus,
            "embeddingsCreated", processed
        ));
    }

    /**
     * Return current AI status and embedding count for a cattle.
     * GET /api/animals/{id}/ai-status
     */
    @Transactional
    @GetMapping("/{id}/ai-status")
    public ResponseEntity<Map<String, Object>> getAiStatus(@PathVariable String id) {
        Cattle cattle = cattleRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Cattle not found: " + id));

        long embCount = embeddingService.countForCattle(id);

        return ResponseEntity.ok(Map.of(
            "cattleId",        cattle.getCattleId(),
            "aiStatus",        cattle.getAiStatus(),
            "embeddingCount",  embCount,
            "imageCount",      cattle.getImages().size()
        ));
    }

    /**
     * List recognition events for the authenticated user (or by cattleId if provided).
     * GET /api/animals/recognition-history?cattleId=&page=0&size=20
     */
    @GetMapping("/recognition-history")
    public ResponseEntity<Map<String, Object>> recognitionHistory(
            @RequestParam(required = false) String cattleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {

        PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<RecognitionEvent> result = (cattleId != null && !cattleId.isBlank())
            ? eventRepository.findByMatchedCattleIdOrderByCreatedAtDesc(cattleId, pr)
            : eventRepository.findBySubmittedByUserIdOrderByCreatedAtDesc(
                principal != null ? principal.getId() : "", pr);

        List<Map<String, Object>> content = result.getContent().stream().map(e -> {
            Cattle matched = e.getMatchedCattleId() != null
                ? cattleRepository.findById(e.getMatchedCattleId()).orElse(null) : null;
            return Map.<String, Object>of(
                "id", e.getId(),
                "status", e.getStatus(),
                "confidence", e.getConfidence() != null ? e.getConfidence() : 0.0,
                "predictedTag", e.getPredictedTag() != null ? e.getPredictedTag() : "",
                "matchedCattleId", e.getMatchedCattleId() != null ? e.getMatchedCattleId() : "",
                "breed", matched != null ? matched.getBreed() : "",
                "topMatchesJson", e.getTopMatchesJson() != null ? e.getTopMatchesJson() : "[]",
                "createdAt", e.getCreatedAt().toString()
            );
        }).toList();

        return ResponseEntity.ok(Map.of(
            "content", content,
            "totalElements", result.getTotalElements(),
            "totalPages", result.getTotalPages(),
            "number", result.getNumber(),
            "size", result.getSize()
        ));
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void saveEvent(UserPrincipal principal, String filename,
                           String matchedCattleId, String predictedTag,
                           double confidence, String status, String topMatchesJson) {
        try {
            eventRepository.save(RecognitionEvent.builder()
                .submittedByUserId(principal != null ? principal.getId() : null)
                .imageFilename(filename)
                .matchedCattleId(matchedCattleId)
                .predictedTag(predictedTag)
                .confidence(confidence)
                .status(status)
                .topMatchesJson(topMatchesJson)
                .build());
        } catch (Exception e) {
            log.warn("Failed to save recognition event: {}", e.getMessage());
        }
    }

    private String storeQueryImage(MultipartFile file) {
        try {
            return fileStorage.store(file);
        } catch (Exception e) {
            log.warn("Could not store query image: {}", e.getMessage());
            return null;
        }
    }

    private String toJson(List<IdentifyAnimalResponse.TopMatch> matches) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < matches.size(); i++) {
            IdentifyAnimalResponse.TopMatch m = matches.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(
                "{\"cattleId\":\"%s\",\"tagNumber\":\"%s\",\"similarity\":%.4f}",
                m.cattleId(), m.tagNumber() != null ? m.tagNumber() : "", m.similarity()));
        }
        return sb.append("]").toString();
    }
}
