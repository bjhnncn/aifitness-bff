package com.aifitness.bff.controller;

import com.aifitness.bff.client.TrainingClient;
import com.aifitness.bff.config.AuthContext;
import com.aifitness.bff.dto.training.TrainingInputs.WorkoutInput;
import com.aifitness.bff.dto.training.TrainingModels.Workout;
import com.aifitness.bff.service.DateRangeValidator;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.ContextValue;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Controller
@Validated
public class WorkoutGraphQlController {

    private final TrainingClient trainingClient;

    public WorkoutGraphQlController(TrainingClient trainingClient) {
        this.trainingClient = trainingClient;
    }

    @QueryMapping
    public List<Workout> workouts(@Argument String from, @Argument String to,
                                  @ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        String auth = AuthContext.require(authorization);
        DateRangeValidator.validate(from, to);
        return trainingClient.workouts(auth, from, to);
    }

    @MutationMapping
    public Workout logWorkout(@Argument @Valid WorkoutInput input,
                              @ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        return trainingClient.logWorkout(AuthContext.require(authorization), input);
    }

    @MutationMapping
    public boolean deleteWorkout(@Argument String id,
                                 @ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        trainingClient.deleteWorkout(AuthContext.require(authorization), id);
        return true;
    }
}

