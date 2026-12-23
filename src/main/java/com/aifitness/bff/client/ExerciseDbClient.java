package com.aifitness.bff.client;
import com.aifitness.bff.dto.exercise.Exercise;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.List;
/**
 * Calls ExerciseDB (RapidAPI). The API key is read from configuration
 * ({@code exercisedb.api-key}) and is never logged.
 */
@Component
public class ExerciseDbClient {
    private static final Logger log = LoggerFactory.getLogger(ExerciseDbClient.class);
    private static final String HOST = "exercisedb.p.rapidapi.com";
    private final RestClient client;
    private final boolean keyConfigured;
    public ExerciseDbClient(RestClient.Builder builder,
                            @Value("${exercisedb.base-url}") String baseUrl,
                            @Value("${exercisedb.api-key:}") String apiKey) {
        this.keyConfigured = apiKey != null && !apiKey.isBlank();
        if (!keyConfigured) {
            log.warn("RAPIDAPI_KEY is not set; exercise queries will fail with UPSTREAM_UNAUTHORIZED");
        }
        this.client = builder
                .baseUrl(baseUrl)
                .defaultHeader("X-RapidAPI-Key", keyConfigured ? apiKey.trim() : "")
                .defaultHeader("X-RapidAPI-Host", HOST)
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    int status = response.getStatusCode().value();
                    if (status == 401) {
                        throw new UpstreamException("UPSTREAM_UNAUTHORIZED", "Exercise service rejected the API key");
                    }
                    if (status == 403) {
                        throw new UpstreamException("UPSTREAM_UNAUTHORIZED",
                                "Exercise service denied access (key not subscribed to ExerciseDB)");
                    }
                    if (status == 429) {
                        throw new UpstreamException("UPSTREAM_RATE_LIMITED", "Exercise service rate limit reached");
                    }
                    throw new UpstreamException("INTERNAL", "Exercise service error");
                })
                .build();
    }
    @Cacheable("bodyParts")
    public List<String> bodyPartList() {
        requireKey();
        return client.get()
                .uri("/exercises/bodyPartList")
                .retrieve()
                .body(new ParameterizedTypeReference<List<String>>() { });
    }
    public List<Exercise> exercisesByBodyPart(String bodyPart) {
        requireKey();
        return client.get()
                .uri("/exercises/bodyPart/{bodyPart}", bodyPart)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Exercise>>() { });
    }
    /**
     * Returns the exercise animation (GIF bytes) from ExerciseDB's authenticated
     * {@code /image} endpoint. Cached per exercise id; failures are not cached.
     */
    @Cacheable(cacheNames = "exerciseImages", unless = "#result == null")
    public byte[] image(String exerciseId) {
        requireKey();
        return client.get()
                .uri(uri -> uri.path("/image")
                        .queryParam("exerciseId", exerciseId)
                        .queryParam("resolution", 180)
                        .build())
                .retrieve()
                .body(byte[].class);
    }

    private void requireKey() {
        if (!keyConfigured) {
            throw new UpstreamException("UPSTREAM_UNAUTHORIZED", "RAPIDAPI_KEY is not configured on the BFF");
        }
    }
}

