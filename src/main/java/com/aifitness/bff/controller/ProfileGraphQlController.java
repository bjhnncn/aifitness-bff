package com.aifitness.bff.controller;

import com.aifitness.bff.client.TrainingClient;
import com.aifitness.bff.config.AuthContext;
import com.aifitness.bff.dto.training.TrainingInputs.ProfileInput;
import com.aifitness.bff.dto.training.TrainingModels.Profile;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.ContextValue;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class ProfileGraphQlController {

    private final TrainingClient trainingClient;

    public ProfileGraphQlController(TrainingClient trainingClient) {
        this.trainingClient = trainingClient;
    }

    @QueryMapping
    public Profile myProfile(@ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        return trainingClient.getProfile(AuthContext.require(authorization));
    }

    @MutationMapping
    public Profile saveProfile(@Argument @Valid ProfileInput input,
                               @ContextValue(name = AuthContext.KEY, required = false) String authorization) {
        return trainingClient.saveProfile(AuthContext.require(authorization), input);
    }
}

