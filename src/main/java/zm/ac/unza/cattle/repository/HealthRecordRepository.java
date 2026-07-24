package zm.ac.unza.cattle.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.HealthRecord;

import java.util.List;

public interface HealthRecordRepository extends JpaRepository<HealthRecord, String> {
    List<HealthRecord> findByCattleIdOrderByDateDesc(String cattleId);
    Page<HealthRecord> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<HealthRecord> findAllByTypeOrderByCreatedAtDesc(HealthRecord.RecordType type, Pageable pageable);
    Page<HealthRecord> findByCattleFarmIdInOrderByCreatedAtDesc(List<String> farmIds, Pageable pageable);
    Page<HealthRecord> findByTypeAndCattleFarmIdInOrderByCreatedAtDesc(HealthRecord.RecordType type, List<String> farmIds, Pageable pageable);
    long countByCattleFarmIdIn(List<String> farmIds);
}
