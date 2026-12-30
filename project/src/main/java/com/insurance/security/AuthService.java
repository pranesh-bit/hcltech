package com.insurance.security;

import com.insurance.api.dto.AuthDtos.*;
import com.insurance.exception.DuplicateEntityException;
import com.insurance.exception.InvalidTokenException;
import com.insurance.jpa.entity.RefreshTokenEntity;
import com.insurance.jpa.entity.UserAccountEntity;
import com.insurance.jpa.repository.RefreshTokenJpaRepository;
import com.insurance.jpa.repository.UserAccountJpaRepository;
import com.insurance.model.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Handles user registration, JWT issuance, refresh-token rotation, and logout revocation.
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserAccountJpaRepository userRepository;
    private final RefreshTokenJpaRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final Clock clock;

    public AuthService(
            UserAccountJpaRepository userRepository,
            RefreshTokenJpaRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            Clock clock
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.clock = clock;
    }

    @Transactional
    public UserProfileResponse register(RegisterRequest request) {
        String username = request.username().strip().toLowerCase();
        String email = request.email().strip().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateEntityException("Username already taken: " + username);
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEntityException("Email already registered: " + email);
        }

        UserAccountEntity saved = userRepository.save(new UserAccountEntity(
                username, email, passwordEncoder.encode(request.password()), UserRole.POLICYHOLDER));
        log.info("Registered user account username={} role={}", saved.getUsername(), saved.getRole());
        return new UserProfileResponse(saved.getUsername(), List.of("ROLE_" + saved.getRole().name()));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().strip(), request.password()));
        UserDetails principal = (UserDetails) authentication.getPrincipal();
        UserAccountEntity account = userRepository.findByUsernameIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new InvalidTokenException("User account not found"));

        log.info("Authenticated user={} successfully", account.getUsername());
        return issueTokenPair(principal, account);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshTokenEntity stored = refreshTokenRepository.findByTokenWithUser(request.refreshToken().strip())
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if (stored.isRevoked()) {
            log.warn("Detected reuse of revoked refresh token for user={}", stored.getUser().getUsername());
            throw new InvalidTokenException("Refresh token has been revoked");
        }
        if (stored.getExpiresAt().isBefore(LocalDateTime.now(clock))) {
            stored.setRevoked(true);
            throw new InvalidTokenException("Refresh token has expired; please login again");
        }

        // Rotate refresh token so stolen tokens cannot be replayed repeatedly
        stored.setRevoked(true);
        UserAccountEntity account = stored.getUser();
        UserDetails principal = User.builder()
                .username(account.getUsername())
                .password(account.getPasswordHash())
                .roles(account.getRole().name())
                .disabled(!account.isEnabled())
                .build();
        return issueTokenPair(principal, account);
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByTokenWithUser(request.refreshToken().strip())
                .ifPresent(token -> token.setRevoked(true));
    }

    private AuthResponse issueTokenPair(UserDetails principal, UserAccountEntity account) {
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshTokenValue = UUID.randomUUID().toString();
        LocalDateTime refreshExpiry = LocalDateTime.now(clock)
                .plusSeconds(jwtService.getRefreshExpirationSeconds());
        refreshTokenRepository.save(new RefreshTokenEntity(refreshTokenValue, account, refreshExpiry));

        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return new AuthResponse(
                accessToken,
                refreshTokenValue,
                "Bearer",
                jwtService.getExpirationSeconds(),
                account.getUsername(),
                roles
        );
    }
}
