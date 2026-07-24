package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.DehorningRecord;

import java.util.List;

public interface DehorningRecordRepository extends JpaRepository<DehorningRecord, String> {
    List<DehorningRecord> findByCattleIdOrderByDehorningDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
