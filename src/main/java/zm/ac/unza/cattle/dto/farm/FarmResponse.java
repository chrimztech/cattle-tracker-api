package zm.ac.unza.cattle.dto.farm;

import zm.ac.unza.cattle.entity.Farm;

import java.time.Instant;

public record FarmResponse(
    String id,
    String name,
    String ownerUserId,
    String ownerUsername,
    String ownerName,
    String ownerPhone,
    String ownerEmail,
    String address,
    Double latitude,
    Double longitude,
    Double farmSizeHectares,
    String notes,
    boolean active,
    Instant createdAt,
    long cattleCount
) {
    public static FarmResponse from(Farm f, long cattleCount) {
        return new FarmResponse(
            f.getId(), f.getName(),
            f.getOwner() != null ? f.getOwner().getId() : null,
            f.getOwner() != null ? f.getOwner().getUsername() : null,
            f.getOwnerName(), f.getOwnerPhone(), f.getOwnerEmail(),
            f.getAddress(), f.getLatitude(), f.getLongitude(),
            f.getFarmSizeHectares(), f.getNotes(), f.isActive(),
            f.getCreatedAt(), cattleCount
        );
    }
}
