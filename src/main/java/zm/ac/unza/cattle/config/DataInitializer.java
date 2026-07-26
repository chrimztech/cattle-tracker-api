package zm.ac.unza.cattle.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import zm.ac.unza.cattle.entity.User;
import zm.ac.unza.cattle.repository.UserRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;
        userRepository.save(
            User.builder().username("admin").password(passwordEncoder.encode("admin123")).role(User.Role.ADMIN).build()
        );
        log.info("Seeded admin account");
    }
}
