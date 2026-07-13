package zm.ac.unza.cattle.dto.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiTagPrediction(
    String predictedTag,
    double confidence,
    List<AiTop5Entry> top5,
    String modelVersion
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AiTop5Entry(String tag, double confidence) {}
}
