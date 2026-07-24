package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.DippingRecord;

import java.util.List;

public interface DippingRecordRepository extends JpaRepository<DippingRecord, String> {
    List<DippingRecord> findByCattleIdOrderByDippingDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
