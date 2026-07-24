package zm.ac.unza.cattle.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import zm.ac.unza.cattle.dto.ai.AiTagPrediction;
import zm.ac.unza.cattle.dto.detection.DetectionLogResponse;
import zm.ac.unza.cattle.entity.DetectionLog;
import zm.ac.unza.cattle.entity.User;
import zm.ac.unza.cattle.repository.DetectionLogRepository;
import zm.ac.unza.cattle.repository.UserRepository;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DetectionService {

    private final DetectionLogRepository detectionLogRepository;
    private final FileStorageService fileStorage;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final AiServiceClient aiServiceClient;

    @Transactional
    public Map<String, Object> detect(MultipartFile image, String userId, String baseUrl) {
        byte[] imageBytes = null;
        String originalFilename = "image.jpg";
        if (image != null && !image.isEmpty()) {
            try {
                imageBytes = image.getBytes();
                if (image.getOriginalFilename() != null) originalFilename = image.getOriginalFilename();
            } catch (IOException e) {
                log.error("Failed to read image bytes: {}", e.getMessage());
            }
        }

        String filename = null;
        if (imageBytes != null) {
            filename = fileStorage.storeBytes(imageBytes, originalFilename);
        }

        AiTagPrediction prediction = null;
        if (imageBytes != null) {
            prediction = aiServiceClient.predictTag(imageBytes, originalFilename);
        }

        List<Map<String, Object>> detections = buildDetections(prediction);

        User user = userId != null ? userRepository.findById(userId).orElse(null) : null;
        String detectJson;
        try {
            detectJson = objectMapper.writeValueAsString(detections);
        } catch (Exception e) {
            detectJson = "[]";
        }

        DetectionLog logEntry = DetectionLog.builder()
            .user(user)
            .imageFilename(filename)
            .detectionCount(detections.size())
            .detectionJson(detectJson)
            .build();
        detectionLogRepository.save(logEntry);

        return Map.of(
            "detections", detections,
            "imageUrl", filename != null ? baseUrl + "/api/detect/images/" + filename : "",
            "modelVersion", prediction != null ? prediction.modelVersion() : "unavailable"
        );
    }

    @Transactional(readOnly = true)
    public Page<DetectionLogResponse> listHistory(Pageable pageable, String baseUrl, UserPrincipal principal) {
        boolean isAdmin = principal != null && principal.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        Page<DetectionLog> page = (isAdmin || principal == null)
            ? detectionLogRepository.findAllByOrderByCreatedAtDesc(pageable)
            : detectionLogRepository.findByUserIdOrderByCreatedAtDesc(principal.getId(), pageable);
        return page.map(logEntry -> DetectionLogResponse.from(logEntry, baseUrl));
    }

    private List<Map<String, Object>> buildDetections(AiTagPrediction prediction) {
        if (prediction == null) {
            log.warn("AI service unavailable — returning empty detections");
            return List.of();
        }

        List<Map<String, Object>> detections = new ArrayList<>();

        // Top prediction as primary detection entry
        detections.add(Map.of(
            "label", prediction.predictedTag(),
            "confidence", prediction.confidence(),
            "box", Map.of("x", 0, "y", 0, "width", 0, "height", 0),
            "source", "classification"
        ));

        // Include remaining top-5 as alternatives (confidence > 0.01)
        if (prediction.top5() != null) {
            prediction.top5().stream()
                .filter(e -> !e.tag().equals(prediction.predictedTag()) && e.confidence() > 0.01)
                .forEach(e -> detections.add(Map.of(
                    "label", e.tag(),
                    "confidence", e.confidence(),
                    "box", Map.of("x", 0, "y", 0, "width", 0, "height", 0),
                    "source", "classification_alt"
                )));
        }

        return detections;
    }
}
