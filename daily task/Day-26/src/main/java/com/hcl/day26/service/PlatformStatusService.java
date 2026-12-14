package com.hcl.day26.service;

import com.hcl.day26.config.PlatformProperties;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PlatformStatusService {

    private final PlatformProperties properties;

    public PlatformStatusService(PlatformProperties properties) {
        this.properties = properties;
    }

    public Map<String, Object> getPlatformSummary() {
        return Map.of(
                "serviceName", properties.serviceName(),
                "environment", properties.environment(),
                "maxBatchSize", properties.maxBatchSize()
        );
    }
}
