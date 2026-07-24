package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.user.UserResponse;
import zm.ac.unza.cattle.entity.User;
import zm.ac.unza.cattle.exception.BadRequestException;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserResponse> listAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse setRole(String id, String role) {
        User user = findById(id);
        try {
            user.setRole(User.Role.valueOf(role.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role: " + role);
        }
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse setEnabled(String id, boolean enabled) {
        User user = findById(id);
        user.setEnabled(enabled);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse createUser(String username, String password, String role, String displayName, String email, String phone) {
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BadRequestException("Username '" + username + "' is already taken");
        }
        if (password == null || password.length() < 6) {
            throw new BadRequestException("Password must be at least 6 characters");
        }
        User.Role userRole;
        try {
            userRole = User.Role.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role: " + role);
        }
        User user = User.builder()
            .username(username)
            .password(passwordEncoder.encode(password))
            .role(userRole)
            .displayName(displayName)
            .email(email)
            .phone(phone)
            .build();
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateProfile(String id, String displayName, String email, String phone) {
        User user = findById(id);
        if (displayName != null) user.setDisplayName(displayName.isBlank() ? null : displayName.trim());
        if (email != null) user.setEmail(email.isBlank() ? null : email.trim());
        if (phone != null) user.setPhone(phone.isBlank() ? null : phone.trim());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse resetPassword(String id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BadRequestException("Password must be at least 6 characters");
        }
        User user = findById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void delete(String id) {
        User user = findById(id);
        userRepository.delete(user);
    }

    private User findById(String id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }
}
