package com.aifitness.bff.controller;

import com.aifitness.bff.client.AuthClient;
import com.aifitness.bff.dto.auth.LoginRequest;
import com.aifitness.bff.dto.auth.LoginResponse;
import com.aifitness.bff.dto.auth.RegisterRequest;
import com.aifitness.bff.dto.auth.RegisterResponse;
import com.aifitness.bff.dto.auth.ResetPasswordRequest;
import com.aifitness.bff.dto.common.MessageResponse;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class AuthGraphQlController {

    private final AuthClient authClient;

    public AuthGraphQlController(AuthClient authClient) {
        this.authClient = authClient;
    }

    @MutationMapping
    public RegisterResponse register(@Argument @Valid RegisterRequest input) {
        return authClient.register(input);
    }

    @MutationMapping
    public LoginResponse login(@Argument @Valid LoginRequest input) {
        return authClient.login(input);
    }

    @MutationMapping
    public MessageResponse resetPassword(@Argument @Valid ResetPasswordRequest input) {
        return authClient.resetPassword(input);
    }
}

