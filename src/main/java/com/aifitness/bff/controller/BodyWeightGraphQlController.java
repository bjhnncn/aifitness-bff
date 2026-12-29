package com.aifitness.bff.controller;

import com.aifitness.bff.client.TrainingClient;
import com.aifitness.bff.config.AuthContext;
import com.aifitness.bff.dto.training.TrainingInputs.WeightInput;
import com.aifitness.bff.dto.training.TrainingModels.WeightEntry;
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
public class BodyWeightGraphQlController {

    private final TrainingClient trainingClient;

    public BodyWeightGraphQlController(TrainingClient trainingClient) {
        this.trainingClient = trainingClient;
    }

    @QueryMapping
    public List<WeightEntry> bodyWeights(@Argument String from, @Argument String to,
                                         @ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        String auth = AuthContext.require(authorization);
        DateRangeValidator.validate(from, to);
        return trainingClient.bodyWeights(auth, from, to);
    }

    @MutationMapping
    public WeightEntry logBodyWeight(@Argument @Valid WeightInput input,
                                     @ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        return trainingClient.logBodyWeight(AuthContext.require(authorization), input);
    }
}

