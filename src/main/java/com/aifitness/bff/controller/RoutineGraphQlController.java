package com.aifitness.bff.controller;

import com.aifitness.bff.client.TrainingClient;
import com.aifitness.bff.config.AuthContext;
import com.aifitness.bff.dto.training.TrainingInputs.RoutineInput;
import com.aifitness.bff.dto.training.TrainingModels.Routine;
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
public class RoutineGraphQlController {

    private final TrainingClient trainingClient;

    public RoutineGraphQlController(TrainingClient trainingClient) {
        this.trainingClient = trainingClient;
    }

    @QueryMapping
    public List<Routine> myRoutines(@ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        return trainingClient.routines(AuthContext.require(authorization));
    }

    @MutationMapping
    public Routine saveRoutine(@Argument @Valid RoutineInput input,
                               @ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        return trainingClient.saveRoutine(AuthContext.require(authorization), input);
    }

    @MutationMapping
    public boolean deleteRoutine(@Argument String id,
                                 @ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        trainingClient.deleteRoutine(AuthContext.require(authorization), id);
        return true;
    }
}

