package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zm.ac.unza.cattle.dto.task.PlannerTaskRequest;
import zm.ac.unza.cattle.dto.task.PlannerTaskResponse;
import zm.ac.unza.cattle.entity.PlannerTask;
import zm.ac.unza.cattle.entity.User;
import zm.ac.unza.cattle.exception.ResourceNotFoundException;
import zm.ac.unza.cattle.repository.PlannerTaskRepository;
import zm.ac.unza.cattle.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlannerTaskService {

    private final PlannerTaskRepository taskRepository;
    private final UserRepository userRepository;

    public List<PlannerTaskResponse> list(String userId) {
        return taskRepository.findByUserIdOrderByDueDateAscCreatedAtDesc(userId)
            .stream().map(PlannerTaskResponse::from).toList();
    }

    @Transactional
    public PlannerTaskResponse create(String userId, PlannerTaskRequest req) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        PlannerTask task = PlannerTask.builder()
            .user(user)
            .title(req.title())
            .description(req.description())
            .dueDate(req.dueDate())
            .priority(req.priority())
            .cattleId(req.cattleId())
            .cattleLabel(req.cattleLabel())
            .build();
        return PlannerTaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public PlannerTaskResponse setStatus(String taskId, String userId, PlannerTask.Status status) {
        PlannerTask task = findOwned(taskId, userId);
        task.setStatus(status);
        return PlannerTaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(String taskId, String userId) {
        taskRepository.delete(findOwned(taskId, userId));
    }

    public long countOpen(String userId) {
        return taskRepository.countByUserIdAndStatus(userId, PlannerTask.Status.OPEN);
    }

    private PlannerTask findOwned(String taskId, String userId) {
        PlannerTask task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        if (!task.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Task not found");
        }
        return task;
    }
}
