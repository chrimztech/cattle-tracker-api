package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import zm.ac.unza.cattle.dto.stats.StatsResponse;
import zm.ac.unza.cattle.repository.BreedingRecordRepository;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.DetectionLogRepository;
import zm.ac.unza.cattle.repository.FarmRepository;
import zm.ac.unza.cattle.repository.HealthRecordRepository;
import zm.ac.unza.cattle.repository.PlannerTaskRepository;
import zm.ac.unza.cattle.repository.UserRepository;
import zm.ac.unza.cattle.repository.WeightRecordRepository;

import zm.ac.unza.cattle.entity.Farm;
import zm.ac.unza.cattle.security.UserPrincipal;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final BreedingRecordRepository breedingRecordRepository;
    private final CattleRepository cattleRepository;
    private final DetectionLogRepository detectionLogRepository;
    private final FarmRepository farmRepository;
    private final HealthRecordRepository healthRecordRepository;
    private final PlannerTaskRepository plannerTaskRepository;
    private final UserRepository userRepository;
    private final WeightRecordRepository weightRecordRepository;

    public StatsResponse getStats(UserPrincipal principal) {
        boolean isAdmin = principal != null && principal.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return globalStats();
        }
        return scopedStats(principal.getId());
    }

    private StatsResponse globalStats() {
        Instant sevenDaysAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);

        long total = cattleRepository.count();
        long recent = cattleRepository.countByRegisteredAtAfter(sevenDaysAgo);
        long detections = detectionLogRepository.countByCreatedAtAfter(startOfDay);
        long users = userRepository.count();

        List<StatsResponse.BreedCount> byBreed = cattleRepository.countByBreed().stream()
            .map(row -> new StatsResponse.BreedCount((String) row[0], (Long) row[1]))
            .toList();

        Map<String, Long> byGender = new LinkedHashMap<>();
        cattleRepository.countByGender().forEach(row -> byGender.put(row[0].toString(), (Long) row[1]));

        long farms = farmRepository.count();
        long healthRecords = healthRecordRepository.count();
        long weightRecords = weightRecordRepository.count();
        long breedingRecords = breedingRecordRepository.count();
        long plannerTasks = plannerTaskRepository.count();

        return new StatsResponse(total, recent, detections, users, byBreed, byGender,
                farms, healthRecords, weightRecords, breedingRecords, plannerTasks);
    }

    private StatsResponse scopedStats(String userId) {
        Instant sevenDaysAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);

        List<String> farmIds = farmRepository.findByOwnerIdOrderByCreatedAtDesc(userId)
            .stream().map(Farm::getId).toList();

        if (farmIds.isEmpty()) {
            return new StatsResponse(0, 0, 0, 0, Collections.emptyList(),
                Collections.emptyMap(), 0, 0, 0, 0,
                plannerTaskRepository.countByUserId(userId));
        }

        long total = cattleRepository.countByFarmIdIn(farmIds);
        long recent = cattleRepository.countByFarmIdInAndRegisteredAtAfter(farmIds, sevenDaysAgo);
        long detections = detectionLogRepository.countByUserIdAndCreatedAtAfter(userId, startOfDay);

        List<StatsResponse.BreedCount> byBreed = cattleRepository.countByBreedForFarms(farmIds).stream()
            .map(row -> new StatsResponse.BreedCount((String) row[0], (Long) row[1]))
            .toList();

        Map<String, Long> byGender = new LinkedHashMap<>();
        cattleRepository.countByGenderForFarms(farmIds).forEach(row -> byGender.put(row[0].toString(), (Long) row[1]));

        long farms = farmIds.size();
        long healthRecords = healthRecordRepository.countByCattleFarmIdIn(farmIds);
        long weightRecords = weightRecordRepository.countByCattleFarmIdIn(farmIds);
        long breedingRecords = breedingRecordRepository.countByCattleFarmIdIn(farmIds);
        long plannerTasks = plannerTaskRepository.countByUserId(userId);

        return new StatsResponse(total, recent, detections, 0, byBreed, byGender,
                farms, healthRecords, weightRecords, breedingRecords, plannerTasks);
    }
}
