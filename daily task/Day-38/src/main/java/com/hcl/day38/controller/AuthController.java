package com.hcl.day38.controller;

import com.hcl.day38.entity.RefreshTokenEntity;
import com.hcl.day38.repository.RefreshTokenRepository;
import com.hcl.day38.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresInSeconds) {}

    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, UserRecord> testUsers;
    private final long refreshExpirationMs;

    private record UserRecord(String passwordHash, List<String> roles) {}

    public AuthController(
            JwtService jwtService,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder encoder,
            @Value("${app.jwt.refresh-expiration-ms:86400000}") long refreshExpirationMs
    ) {
        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = encoder;
        this.refreshExpirationMs = refreshExpirationMs;
        this.testUsers = Map.of(
                "alice", new UserRecord(encoder.encode("alice123"), List.of("ROLE_USER")),
                "bob", new UserRecord(encoder.encode("bob123"), List.of("ROLE_USER")),
                "admin", new UserRecord(encoder.encode("admin123"), List.of("ROLE_ADMIN"))
        );
    }

    @PostMapping("/login")
    @Transactional
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        UserRecord user = testUsers.get(request.username());
        if (user == null || !matchesPassword(request.password(), user.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        String accessToken = jwtService.generateAccessToken(request.username(), user.roles());
        String refreshToken = UUID.randomUUID().toString();
        refreshTokenRepository.save(new RefreshTokenEntity(
                refreshToken, request.username(), Instant.now().plusMillis(refreshExpirationMs)));
        return new TokenResponse(accessToken, refreshToken, "Bearer", jwtService.getAccessExpirationSeconds());
    }

    @PostMapping("/refresh")
    @Transactional
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        RefreshTokenEntity stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown refresh token"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token revoked or expired");
        }
        stored.setRevoked(true);
        UserRecord user = testUsers.get(stored.getUsername());
        String newAccess = jwtService.generateAccessToken(stored.getUsername(), user.roles());
        String newRefresh = UUID.randomUUID().toString();
        refreshTokenRepository.save(new RefreshTokenEntity(
                newRefresh, stored.getUsername(), Instant.now().plusMillis(refreshExpirationMs)));
        return new TokenResponse(newAccess, newRefresh, "Bearer", jwtService.getAccessExpirationSeconds());
    }

    @PostMapping("/logout")
    @Transactional
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken()).ifPresent(t -> t.setRevoked(true));
        return ResponseEntity.noContent().build();
    }

    private boolean matchesPassword(String raw, String hash) {
        return passwordEncoder.matches(raw, hash);
    }
}
