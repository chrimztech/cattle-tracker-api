package zm.ac.unza.cattle.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

@Configuration
public class AiServiceConfig {

    @Value("${app.ai-service.url:http://localhost:8000}")
    private String aiServiceUrl;

    @Bean(name = "aiRestClient")
    public RestClient aiRestClient() {
        // Force HTTP/1.1 — FastAPI/uvicorn drops multipart body during h2c upgrade
        HttpClient http11 = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();
        return RestClient.builder()
            .baseUrl(aiServiceUrl)
            .requestFactory(new JdkClientHttpRequestFactory(http11))
            .build();
    }
}
