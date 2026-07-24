package zm.ac.unza.cattle.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import zm.ac.unza.cattle.dto.user.UserResponse;
import zm.ac.unza.cattle.service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping
    public List<UserResponse> listUsers() {
        return userService.listAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@RequestBody Map<String, String> body) {
        return userService.createUser(
            body.get("username"), body.get("password"), body.getOrDefault("role", "USER"),
            body.get("displayName"), body.get("email"), body.get("phone")
        );
    }

    @PatchMapping("/{id}/profile")
    public UserResponse updateProfile(@PathVariable String id, @RequestBody Map<String, String> body) {
        return userService.updateProfile(id, body.get("displayName"), body.get("email"), body.get("phone"));
    }

    @PatchMapping("/{id}/role")
    public UserResponse setRole(@PathVariable String id, @RequestBody Map<String, String> body) {
        return userService.setRole(id, body.get("role"));
    }

    @PatchMapping("/{id}/enabled")
    public UserResponse setEnabled(@PathVariable String id, @RequestBody Map<String, Boolean> body) {
        return userService.setEnabled(id, body.get("enabled"));
    }

    @PatchMapping("/{id}/password")
    public UserResponse resetPassword(@PathVariable String id, @RequestBody Map<String, String> body) {
        return userService.resetPassword(id, body.get("password"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable String id) {
        userService.delete(id);
    }
}
