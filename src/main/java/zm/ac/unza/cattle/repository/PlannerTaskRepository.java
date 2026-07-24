package zm.ac.unza.cattle.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zm.ac.unza.cattle.entity.PlannerTask;

import java.util.List;

public interface PlannerTaskRepository extends JpaRepository<PlannerTask, String> {
    List<PlannerTask> findByUserIdOrderByDueDateAscCreatedAtDesc(String userId);
    long countByUserIdAndStatus(String userId, PlannerTask.Status status);
    long countByUserId(String userId);
}
