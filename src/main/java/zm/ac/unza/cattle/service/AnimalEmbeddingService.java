package zm.ac.unza.cattle.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import zm.ac.unza.cattle.dto.ai.AiEmbeddingResponse;
import zm.ac.unza.cattle.repository.CattleEmbeddingJdbcRepository;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnimalEmbeddingService {

    private final CattleEmbeddingJdbcRepository embeddingRepo;
    private final AiServiceClient aiServiceClient;

    public boolean saveEmbeddingForImage(String cattleId, String imageId, MultipartFile file) {
        AiEmbeddingResponse resp = aiServiceClient.extractEmbedding(file);
        if (resp == null || resp.embedding() == null || resp.embedding().isEmpty()) {
            return false;
        }
        double[] vec = resp.embedding().stream().mapToDouble(Double::doubleValue).toArray();
        embeddingRepo.save(cattleId, imageId, vec, resp.modelVersion());
        log.debug("Saved embedding dim={} for cattle={} image={}", vec.length, cattleId, imageId);
        return true;
    }

    public boolean saveEmbeddingForImageData(String cattleId, String imageId,
                                             byte[] data, String filename, String contentType) {
        AiEmbeddingResponse resp = aiServiceClient.extractEmbedding(data, filename, contentType);
        if (resp == null || resp.embedding() == null || resp.embedding().isEmpty()) {
            return false;
        }
        double[] vec = resp.embedding().stream().mapToDouble(Double::doubleValue).toArray();
        embeddingRepo.save(cattleId, imageId, vec, resp.modelVersion());
        log.debug("Saved embedding dim={} for cattle={} image={}", vec.length, cattleId, imageId);
        return true;
    }

    public List<ScoredMatch> findNearest(double[] queryEmbedding, int topK) {
        List<CattleEmbeddingJdbcRepository.EmbeddingRecord> all = embeddingRepo.findAll();
        return all.stream()
            .map(rec -> new ScoredMatch(rec.cattleId(), cosine(queryEmbedding, rec.embedding())))
            .sorted(Comparator.comparingDouble(ScoredMatch::similarity).reversed())
            .limit(topK)
            .toList();
    }

    public long countForCattle(String cattleId) {
        return embeddingRepo.countByCattleId(cattleId);
    }

    public int deleteForCattle(String cattleId) {
        return embeddingRepo.deleteByCattleId(cattleId);
    }

    private double cosine(double[] a, double[] b) {
        if (a.length != b.length || a.length == 0) return 0.0;
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot   += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public record ScoredMatch(String cattleId, double similarity) {}
}
