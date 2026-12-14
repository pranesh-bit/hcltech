package com.hcl.day26.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Externalizes three application settings bound from YAML profiles.
 */
@ConfigurationProperties(prefix = "app.platform")
public record PlatformProperties(
        String serviceName,
        String environment,
        int maxBatchSize
) {}
