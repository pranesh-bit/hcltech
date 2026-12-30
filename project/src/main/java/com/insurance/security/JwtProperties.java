package com.insurance.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalizes JWT signing and expiry configuration from application YAML.
 */
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        String secret,
        long expirationMs,
        long refreshExpirationMs
) {}
