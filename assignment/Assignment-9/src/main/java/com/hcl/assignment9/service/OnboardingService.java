package com.hcl.assignment9.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OnboardingService {

    private static final Logger log = LoggerFactory.getLogger(OnboardingService.class);
    private final Set<String> registeredUsernames = ConcurrentHashMap.newKeySet();

    public record AccountResult(String username, String status) {}

    public AccountResult register(String username, String rawPassword, boolean simulateDownstreamFailure) {
        String normalizedUser = username.strip().toLowerCase();
        // Sanitized INFO log: logs non-sensitive username only — never password or raw email PII
        log.info("Processing onboarding request for username={}", normalizedUser);

        if (simulateDownstreamFailure) {
            throw new IllegalStateException("Downstream identity ledger unavailable");
        }
        if (!registeredUsernames.add(normalizedUser)) {
            throw new IllegalArgumentException("Username already registered: " + normalizedUser);
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password length requirement failed");
        }

        log.info("Onboarding succeeded for username={}", normalizedUser);
        return new AccountResult(normalizedUser, "ACTIVE");
    }
}
