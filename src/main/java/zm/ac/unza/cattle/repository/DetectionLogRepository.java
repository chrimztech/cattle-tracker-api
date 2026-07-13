package zm.ac.unza.cattle.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.DetectionLog;

import java.time.Instant;

public interface DetectionLogRepository extends JpaRepository<DetectionLog, String> {
    long countByCreatedAtAfter(Instant since);
    Page<DetectionLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
