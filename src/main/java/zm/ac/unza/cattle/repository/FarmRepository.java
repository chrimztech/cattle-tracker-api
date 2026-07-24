package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.Farm;

import java.util.List;

public interface FarmRepository extends JpaRepository<Farm, String> {
    List<Farm> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
    List<Farm> findAllByOrderByCreatedAtDesc();
    long countByOwnerId(String ownerId);
}
