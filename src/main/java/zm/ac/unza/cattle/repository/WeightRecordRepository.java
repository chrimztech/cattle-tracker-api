package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.WeightRecord;

import java.util.List;

public interface WeightRecordRepository extends JpaRepository<WeightRecord, String> {
    List<WeightRecord> findByCattleIdOrderByRecordedOnAsc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
