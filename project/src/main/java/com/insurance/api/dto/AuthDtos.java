package com.insurance.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class AuthDtos {

    private AuthDtos() {}

    @Schema(description = "Request payload to register a new policyholder account")
    public record RegisterRequest(
            @NotBlank(message = "Username is required")
            @Size(min = 3, max = 50, message = "Username must be 3-50 characters")
            @Schema(example = "aarav.user")
            String username,

            @NotBlank(message = "Email is required")
            @Email(message = "Email must be valid")
            @Schema(example = "aarav.user@example.com")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 60, message = "Password must be 6-60 characters")
            @Schema(example = "TestPass@123")
            String password
    ) {}

    @Schema(description = "Login credentials for obtaining access & refresh JWT tokens")
    public record LoginRequest(
            @NotBlank(message = "Username is required")
            @Schema(example = "admin")
            String username,

            @NotBlank(message = "Password is required")
            @Schema(example = "admin123")
            String password
    ) {}

    @Schema(description = "Refresh token payload for access-token renewal and refresh rotation")
    public record RefreshTokenRequest(
            @NotBlank(message = "Refresh token is required")
            @Schema(example = "550e8400-e29b-41d4-a716-446655440000")
            String refreshToken
    ) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresInSeconds,
            String username,
            List<String> roles
    ) {}

    public record UserProfileResponse(
            String username,
            List<String> roles
    ) {}
}
