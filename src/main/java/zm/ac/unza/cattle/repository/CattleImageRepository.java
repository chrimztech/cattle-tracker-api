package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.CattleImage;

import java.util.List;

public interface CattleImageRepository extends JpaRepository<CattleImage, String> {
    List<CattleImage> findByCattleId(String cattleId);
}
