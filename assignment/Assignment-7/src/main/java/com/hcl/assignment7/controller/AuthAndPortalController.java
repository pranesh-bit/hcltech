package com.hcl.assignment7.controller;

import com.hcl.assignment7.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthAndPortalController {

    public record LoginRequest(
            @NotBlank(message = "Username is required") String username,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record TokenResponse(
            String token,
            String tokenType,
            long expiresInSeconds,
            String username,
            List<String> roles
    ) {}

    public record CreateStudentAdminRequest(
            @NotBlank String rollNumber,
            @NotBlank String fullName
    ) {}

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthAndPortalController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @GetMapping("/public/health")
    public Map<String, Object> publicHealth() {
        return Map.of("status", "UP", "service", "student-security-jwt", "timestamp", Instant.now().toString());
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Object> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
            UserDetails principal = (UserDetails) auth.getPrincipal();
            String token = jwtService.generateToken(principal);
            List<String> roles = principal.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();
            return ResponseEntity.ok(new TokenResponse(
                    token, "Bearer", jwtService.getExpirationSeconds(), principal.getUsername(), roles));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", 401, "error", "Unauthorized", "message", "Invalid test credentials"));
        }
    }

    @GetMapping("/student/profile")
    public Map<String, Object> studentProfile(Authentication authentication) {
        return Map.of(
                "username", authentication.getName(),
                "roles", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList(),
                "department", "Computer Science"
        );
    }

    @GetMapping("/student/grades")
    public Map<String, Object> studentGrades(Authentication authentication) {
        return Map.of(
                "username", authentication.getName(),
                "semester", 6,
                "cgpa", 8.92
        );
    }

    @GetMapping("/admin/audit")
    public Map<String, Object> adminAudit(Authentication authentication) {
        return Map.of(
                "auditor", authentication.getName(),
                "activePolicies", "STATELESS_JWT_RBAC",
                "totalManagedAccounts", 2
        );
    }

    @PostMapping("/admin/students")
    public ResponseEntity<Map<String, Object>> adminCreateStudent(
            @Valid @RequestBody CreateStudentAdminRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "rollNumber", request.rollNumber(),
                "fullName", request.fullName(),
                "createdBy", authentication.getName()
        ));
    }
}
