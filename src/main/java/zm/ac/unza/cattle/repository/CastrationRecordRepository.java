package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.CastrationRecord;

import java.util.List;

public interface CastrationRecordRepository extends JpaRepository<CastrationRecord, String> {
    List<CastrationRecord> findByCattleIdOrderByCastrationDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
