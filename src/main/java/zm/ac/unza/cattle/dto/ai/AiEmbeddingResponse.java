package zm.ac.unza.cattle.dto.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiEmbeddingResponse(
    List<Double> embedding,
    int dimension,
    String modelVersion
) {}
