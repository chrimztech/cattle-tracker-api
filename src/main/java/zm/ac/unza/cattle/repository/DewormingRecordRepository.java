package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.DewormingRecord;

import java.util.List;

public interface DewormingRecordRepository extends JpaRepository<DewormingRecord, String> {
    List<DewormingRecord> findByCattleIdOrderByDewormingDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
