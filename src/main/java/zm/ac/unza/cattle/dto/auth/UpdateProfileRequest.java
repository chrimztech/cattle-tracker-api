package zm.ac.unza.cattle.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 100) String displayName,
    @Email @Size(max = 150) String email,
    @Size(max = 30) String phone
) {}
