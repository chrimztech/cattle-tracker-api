package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.SaleRecord;

import java.util.List;

public interface SaleRecordRepository extends JpaRepository<SaleRecord, String> {
    List<SaleRecord> findByCattleIdOrderBySaleDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
