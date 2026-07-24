package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.BrandingRecord;

import java.util.List;

public interface BrandingRecordRepository extends JpaRepository<BrandingRecord, String> {
    List<BrandingRecord> findByCattleIdOrderByBrandingDateDesc(String cattleId);
    void deleteByCattleId(String cattleId);
    long countByCattleFarmIdIn(List<String> farmIds);
}
