package zm.ac.unza.cattle.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RecognitionDecisionService {

    @Value("${app.ai.match-high-threshold:0.85}")
    private double highThreshold;

    @Value("${app.ai.match-low-threshold:0.65}")
    private double lowThreshold;

    public String decide(double topSimilarity) {
        if (topSimilarity >= highThreshold) return "MATCHED";
        if (topSimilarity >= lowThreshold)  return "REVIEW_REQUIRED";
        return "UNKNOWN_OR_UNCERTAIN";
    }

    public double getHighThreshold() { return highThreshold; }
    public double getLowThreshold()  { return lowThreshold; }
}
