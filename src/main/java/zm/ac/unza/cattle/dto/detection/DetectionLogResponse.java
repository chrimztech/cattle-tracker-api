package zm.ac.unza.cattle.dto.detection;

import zm.ac.unza.cattle.entity.DetectionLog;

import java.time.Instant;

public record DetectionLogResponse(
    String id,
    String username,
    String imageUrl,
    int detectionCount,
    String detectionJson,
    Instant createdAt
) {
    public static DetectionLogResponse from(DetectionLog log, String baseUrl) {
        String imgUrl = log.getImageFilename() != null
            ? baseUrl + "/api/detect/images/" + log.getImageFilename()
            : null;
        String username = log.getUser() != null ? log.getUser().getUsername() : "anonymous";
        return new DetectionLogResponse(
            log.getId(), username, imgUrl,
            log.getDetectionCount(), log.getDetectionJson(), log.getCreatedAt()
        );
    }
}
