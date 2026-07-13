package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.auth.AuthResponse;
import zm.ac.unza.cattle.dto.auth.ChangePasswordRequest;
import zm.ac.unza.cattle.dto.auth.LoginRequest;
import zm.ac.unza.cattle.dto.auth.ProfileResponse;
import zm.ac.unza.cattle.dto.auth.RegisterRequest;
import zm.ac.unza.cattle.dto.auth.UpdateProfileRequest;
import zm.ac.unza.cattle.entity.User;
import zm.ac.unza.cattle.exception.BadRequestException;
import zm.ac.unza.cattle.repository.UserRepository;
import zm.ac.unza.cattle.security.JwtTokenProvider;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByUsernameIgnoreCase(req.username())) {
            throw new BadRequestException("Username '" + req.username() + "' is already taken");
        }
        User user = User.builder()
            .username(req.username())
            .password(passwordEncoder.encode(req.password()))
            .role(User.Role.USER)
            .build();
        user = userRepository.save(user);
        String token = jwtTokenProvider.generateToken(user.getId());
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByUsernameIgnoreCase(req.username())
            .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        if (!user.isEnabled()) {
            throw new BadCredentialsException("Account is disabled");
        }
        String token = jwtTokenProvider.generateToken(user.getId());
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getRole().name());
    }

    @Transactional
    public void changePassword(String userId, ChangePasswordRequest req) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BadRequestException("User not found"));
        if (!passwordEncoder.matches(req.currentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
    }

    public ProfileResponse getProfile(String userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BadRequestException("User not found"));
        return ProfileResponse.from(user);
    }

    @Transactional
    public ProfileResponse updateProfile(String userId, UpdateProfileRequest req) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BadRequestException("User not found"));
        if (req.displayName() != null) user.setDisplayName(req.displayName().isBlank() ? null : req.displayName().trim());
        if (req.email() != null) user.setEmail(req.email().isBlank() ? null : req.email().trim());
        if (req.phone() != null) user.setPhone(req.phone().isBlank() ? null : req.phone().trim());
        return ProfileResponse.from(userRepository.save(user));
    }
}
