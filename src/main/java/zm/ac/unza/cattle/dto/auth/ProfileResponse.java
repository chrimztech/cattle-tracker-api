package zm.ac.unza.cattle.dto.auth;

import zm.ac.unza.cattle.entity.User;

import java.time.Instant;

public record ProfileResponse(
    String id,
    String username,
    String role,
    String displayName,
    String email,
    String phone,
    boolean enabled,
    Instant createdAt
) {
    public static ProfileResponse from(User u) {
        return new ProfileResponse(
            u.getId(), u.getUsername(), u.getRole().name(),
            u.getDisplayName(), u.getEmail(), u.getPhone(),
            u.isEnabled(), u.getCreatedAt()
        );
    }
}
