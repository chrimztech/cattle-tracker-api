package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.WeaningRecord;

import java.util.List;

public interface WeaningRecordRepository extends JpaRepository<WeaningRecord, String> {
    List<WeaningRecord> findByCattleIdOrderByWeaningDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
