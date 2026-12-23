package com.aifitness.bff.client;

import com.aifitness.bff.dto.auth.LoginRequest;
import com.aifitness.bff.dto.auth.LoginResponse;
import com.aifitness.bff.dto.auth.RegisterRequest;
import com.aifitness.bff.dto.auth.RegisterResponse;
import com.aifitness.bff.dto.auth.ResetPasswordRequest;
import com.aifitness.bff.dto.common.MessageResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Calls the auth endpoints of {@code aifitness-service}. */
@Component
public class AuthClient {

    private final RestClient serviceRestClient;

    public AuthClient(RestClient serviceRestClient) {
        this.serviceRestClient = serviceRestClient;
    }

    public RegisterResponse register(RegisterRequest request) {
        return serviceRestClient.post()
                .uri("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(RegisterResponse.class);
    }

    public LoginResponse login(LoginRequest request) {
        return serviceRestClient.post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(LoginResponse.class);
    }

    public MessageResponse resetPassword(ResetPasswordRequest request) {
        return serviceRestClient.post()
                .uri("/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(MessageResponse.class);
    }
}

