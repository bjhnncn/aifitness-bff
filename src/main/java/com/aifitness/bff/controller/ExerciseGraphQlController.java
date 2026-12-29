package com.aifitness.bff.controller;
import com.aifitness.bff.client.ExerciseDbClient;
import com.aifitness.bff.client.UpstreamException;
import com.aifitness.bff.dto.exercise.Exercise;
import com.aifitness.bff.dto.exercise.PlanTier;
import com.aifitness.bff.exception.BadUserInputException;
import com.aifitness.bff.service.BodyPartFilter;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
@Controller
public class ExerciseGraphQlController {
    private static final Logger log = LoggerFactory.getLogger(ExerciseGraphQlController.class);
    /** ExerciseDB's body-part list is effectively static; used only when it is rate limited. */
    private static final List<String> FALLBACK_BODY_PARTS = List.of(
            "back", "cardio", "chest", "lower arms", "lower legs",
            "neck", "shoulders", "upper arms", "upper legs", "waist");
    /** Max parallel /image calls for one list, to stay inside the RapidAPI rate limit. */
    private static final int IMAGE_CONCURRENCY = 4;
    private final ExerciseDbClient exerciseDbClient;
    private final ExecutorService imageExecutor = Executors.newFixedThreadPool(IMAGE_CONCURRENCY);
    public ExerciseGraphQlController(ExerciseDbClient exerciseDbClient) {
        this.exerciseDbClient = exerciseDbClient;
    }
    @PreDestroy
    void shutdown() {
        imageExecutor.shutdown();
    }
    @QueryMapping
    public List<String> bodyParts(@Argument PlanTier plan) {
        List<String> all;
        try {
            all = exerciseDbClient.bodyPartList();
        } catch (UpstreamException ex) {
            if (!"UPSTREAM_RATE_LIMITED".equals(ex.getCode())) {
                throw ex;
            }
            all = FALLBACK_BODY_PARTS;
        }
        return BodyPartFilter.filter(plan, all);
    }
    @QueryMapping
    public List<Exercise> exercises(@Argument String bodyPart) {
        List<Exercise> list = exerciseDbClient.exercisesByBodyPart(bodyPart);
        return list == null ? List.of() : list;
    }
    @QueryMapping
    public Exercise exerciseByName(@Argument String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty() || trimmed.length() > 60) {
            throw new BadUserInputException("name must be 1-60 characters");
        }
        return exerciseDbClient.exerciseByName(trimmed);
    }

    /**
     * Resolves {@code Exercise.gifDataUrl} for a whole list at once. Runs only when the client
     * selects the field. Images are cached per exercise id in {@link ExerciseDbClient#image}.
     * A failed image yields no entry (null field) and never fails the list; after a rate-limit
     * response the remaining images in the batch are skipped to save quota.
     */
    @BatchMapping(typeName = "Exercise", field = "gifDataUrl")
    public Map<Exercise, String> gifDataUrl(List<Exercise> exercises) {
        AtomicBoolean stop = new AtomicBoolean(false);
        Map<Exercise, Future<String>> futures = new HashMap<>();
        for (Exercise exercise : exercises) {
            futures.put(exercise, imageExecutor.submit(() -> {
                if (stop.get()) {
                    return null;
                }
                try {
                    byte[] bytes = exerciseDbClient.image(exercise.id());
                    return bytes == null || bytes.length == 0
                            ? null
                            : "data:image/gif;base64," + Base64.getEncoder().encodeToString(bytes);
                } catch (UpstreamException ex) {
                    if ("UPSTREAM_RATE_LIMITED".equals(ex.getCode())
                            || "UPSTREAM_UNAUTHORIZED".equals(ex.getCode())) {
                        stop.set(true);
                    }
                    log.warn("Exercise image unavailable for id {}: {}", exercise.id(), ex.getCode());
                    return null;
                } catch (RuntimeException ex) {
                    log.warn("Exercise image failed for id {}", exercise.id());
                    return null;
                }
            }));
        }
        Map<Exercise, String> result = new HashMap<>();
        for (Map.Entry<Exercise, Future<String>> entry : futures.entrySet()) {
            try {
                String value = entry.getValue().get();
                if (value != null) {
                    result.put(entry.getKey(), value);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ex) {
                // image task failed: leave this exercise's gifDataUrl null
            }
        }
        return result;
    }
}