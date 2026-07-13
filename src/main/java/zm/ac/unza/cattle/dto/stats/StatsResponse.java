package zm.ac.unza.cattle.dto.stats;

import java.util.List;
import java.util.Map;

public record StatsResponse(
    long totalCattle,
    long recentRegistrations,
    long detectionCount,
    long totalUsers,
    List<BreedCount> byBreed,
    Map<String, Long> byGender,
    long totalFarms,
    long totalHealthRecords,
    long totalWeightRecords,
    long totalBreedingRecords,
    long totalPlannerTasks
) {
    public record BreedCount(String breed, long count) {}
}
