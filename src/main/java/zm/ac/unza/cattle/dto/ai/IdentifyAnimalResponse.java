package zm.ac.unza.cattle.dto.ai;

import java.util.List;

public record IdentifyAnimalResponse(
    String status,
    Double confidence,
    String matchedCattleId,
    String tagNumber,
    String breed,
    String gender,
    String colour,
    String farm,
    List<TopMatch> topMatches
) {
    public record TopMatch(String cattleId, String tagNumber, double similarity) {}
}
