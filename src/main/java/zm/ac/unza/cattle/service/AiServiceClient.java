package zm.ac.unza.cattle.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import zm.ac.unza.cattle.dto.ai.AiEmbeddingResponse;
import zm.ac.unza.cattle.dto.ai.AiTagPrediction;

import java.io.IOException;

@Slf4j
@Service
public class AiServiceClient {

    private final RestClient restClient;

    public AiServiceClient(@Qualifier("aiRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public AiTagPrediction predictTag(MultipartFile file) {
        try {
            MultiValueMap<String, Object> parts = buildFileParts(file);
            return restClient.post()
                .uri("/predict-tag")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(parts)
                .retrieve()
                .body(AiTagPrediction.class);
        } catch (Exception e) {
            log.error("AI service /predict-tag failed: {}", e.getMessage());
            return null;
        }
    }

    public AiTagPrediction predictTag(byte[] imageBytes, String filename) {
        try {
            String name = filename != null ? filename : "image.jpg";
            MultiValueMap<String, Object> parts = buildParts(imageBytes, name);
            return restClient.post()
                .uri("/predict-tag")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(parts)
                .retrieve()
                .body(AiTagPrediction.class);
        } catch (Exception e) {
            log.error("AI service /predict-tag failed: {}", e.getMessage());
            return null;
        }
    }

    public AiEmbeddingResponse extractEmbedding(MultipartFile file) {
        try {
            return extractEmbeddingRaw(file.getBytes(),
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg");
        } catch (IOException e) {
            log.error("AI service /extract-embedding read failed: {}", e.getMessage());
            return null;
        }
    }

    public AiEmbeddingResponse extractEmbedding(byte[] data, String filename, String contentType) {
        String name = filename != null ? filename : "image.jpg";
        return extractEmbeddingRaw(data, name);
    }

    private AiEmbeddingResponse extractEmbeddingRaw(byte[] bytes, String filename) {
        try {
            MultiValueMap<String, Object> parts = buildParts(bytes, filename);
            return restClient.post()
                .uri("/extract-embedding")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(parts)
                .retrieve()
                .body(AiEmbeddingResponse.class);
        } catch (Exception e) {
            log.error("AI service /extract-embedding failed: {}", e.getMessage());
            return null;
        }
    }

    private MultiValueMap<String, Object> buildFileParts(MultipartFile file) throws IOException {
        return buildParts(file.getBytes(),
            file.getOriginalFilename() != null ? file.getOriginalFilename() : "image.jpg");
    }

    private MultiValueMap<String, Object> buildParts(byte[] bytes, String filename) {
        ByteArrayResource resource = new ByteArrayResource(bytes) {
            @Override public String getFilename() { return filename; }
        };
        HttpHeaders partHeaders = new HttpHeaders();
        partHeaders.setContentType(MediaType.IMAGE_JPEG);
        partHeaders.setContentDispositionFormData("file", filename);
        HttpEntity<ByteArrayResource> part = new HttpEntity<>(resource, partHeaders);
        MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
        parts.add("file", part);
        return parts;
    }
}
