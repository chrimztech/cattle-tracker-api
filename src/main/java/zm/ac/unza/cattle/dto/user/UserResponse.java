package zm.ac.unza.cattle.dto.user;

import zm.ac.unza.cattle.entity.User;

import java.time.Instant;

public record UserResponse(
    String id,
    String username,
    String role,
    boolean enabled,
    String displayName,
    String email,
    String phone,
    Instant createdAt
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getRole().name(), u.isEnabled(),
            u.getDisplayName(), u.getEmail(), u.getPhone(), u.getCreatedAt());
    }
}
