package zm.ac.unza.cattle.dto.auth;

public record AuthResponse(
    String token,
    String id,
    String username,
    String role
) {}
