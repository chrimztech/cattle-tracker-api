package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.BreedingRecord;

import java.util.List;

public interface BreedingRecordRepository extends JpaRepository<BreedingRecord, String> {
    List<BreedingRecord> findByCattleIdOrderByBreedingDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
