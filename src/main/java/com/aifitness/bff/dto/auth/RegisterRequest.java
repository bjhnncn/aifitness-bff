package com.aifitness.bff.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank @Email String email,
        @Pattern(regexp = "\\d{10}", message = "phone must be exactly 10 digits") String phone,
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
                message = "password must be 8+ characters with upper-case, lower-case and a digit") String password) {
}

