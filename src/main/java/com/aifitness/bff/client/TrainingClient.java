package com.aifitness.bff.client;

import com.aifitness.bff.dto.training.TrainingInputs.ProfileInput;
import com.aifitness.bff.dto.training.TrainingInputs.RoutineInput;
import com.aifitness.bff.dto.training.TrainingInputs.WeightInput;
import com.aifitness.bff.dto.training.TrainingInputs.WorkoutInput;
import com.aifitness.bff.dto.training.TrainingModels.Profile;
import com.aifitness.bff.dto.training.TrainingModels.Routine;
import com.aifitness.bff.dto.training.TrainingModels.WeightEntry;
import com.aifitness.bff.dto.training.TrainingModels.Workout;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Calls the training endpoints of {@code aifitness-service}. Every call forwards the caller's
 * {@code Authorization} header; the user is identified by the service from the token only.
 */
@Component
public class TrainingClient {

    private final RestClient serviceRestClient;

    public TrainingClient(RestClient serviceRestClient) {
        this.serviceRestClient = serviceRestClient;
    }

    public Profile getProfile(String authorization) {
        try {
            return serviceRestClient.get().uri("/profile")
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve().body(Profile.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    public Profile saveProfile(String authorization, ProfileInput input) {
        return serviceRestClient.put().uri("/profile")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(MediaType.APPLICATION_JSON)
                .body(input)
                .retrieve().body(Profile.class);
    }

    public List<Workout> workouts(String authorization, String from, String to) {
        return serviceRestClient.get()
                .uri(b -> b.path("/workouts").queryParam("from", from).queryParam("to", to).build())
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve().body(new ParameterizedTypeReference<List<Workout>>() { });
    }

    public Workout logWorkout(String authorization, WorkoutInput input) {
        return serviceRestClient.post().uri("/workouts")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(MediaType.APPLICATION_JSON)
                .body(input)
                .retrieve().body(Workout.class);
    }

    public void deleteWorkout(String authorization, String id) {
        serviceRestClient.delete().uri("/workouts/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve().toBodilessEntity();
    }

    public List<WeightEntry> bodyWeights(String authorization, String from, String to) {
        return serviceRestClient.get()
                .uri(b -> b.path("/body-weights").queryParam("from", from).queryParam("to", to).build())
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve().body(new ParameterizedTypeReference<List<WeightEntry>>() { });
    }

    public WeightEntry logBodyWeight(String authorization, WeightInput input) {
        return serviceRestClient.put().uri("/body-weights")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(MediaType.APPLICATION_JSON)
                .body(input)
                .retrieve().body(WeightEntry.class);
    }

    public List<Routine> routines(String authorization) {
        return serviceRestClient.get().uri("/routines")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve().body(new ParameterizedTypeReference<List<Routine>>() { });
    }

    public Routine saveRoutine(String authorization, RoutineInput input) {
        return serviceRestClient.post().uri("/routines")
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(MediaType.APPLICATION_JSON)
                .body(input)
                .retrieve().body(Routine.class);
    }

    public void deleteRoutine(String authorization, String id) {
        serviceRestClient.delete().uri("/routines/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .retrieve().toBodilessEntity();
    }
}

