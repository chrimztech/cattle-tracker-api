package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.DeathCullingRecord;

import java.util.List;

public interface DeathCullingRecordRepository extends JpaRepository<DeathCullingRecord, String> {
    List<DeathCullingRecord> findByCattleIdOrderByEventDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
