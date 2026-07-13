package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
}
