package org.example.insuranceapp.web.dto.auth;

public record LoginResponse(
        String token,
        String email,
        String role,
        String firstName,
        String lastName
) {
}