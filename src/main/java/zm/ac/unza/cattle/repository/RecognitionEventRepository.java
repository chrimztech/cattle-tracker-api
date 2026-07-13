package zm.ac.unza.cattle.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.RecognitionEvent;

public interface RecognitionEventRepository extends JpaRepository<RecognitionEvent, String> {
    Page<RecognitionEvent> findBySubmittedByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
    Page<RecognitionEvent> findByMatchedCattleIdOrderByCreatedAtDesc(String cattleId, Pageable pageable);
}
