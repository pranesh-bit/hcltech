package com.insurance.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.time.Clock;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Module 6 — Spring Core Concepts:
 * Demonstrates {@code @Configuration} + {@code @Bean}, singleton vs {@code @Scope("prototype")},
 * bean lifecycle callbacks ({@code @PostConstruct} / {@code @PreDestroy}), and OpenAPI metadata configuration.
 */
@Configuration
public class InsuranceBeanConfig {

    @Value("${spring.application.name:insurance-policy-claims-system}")
    private String applicationName;

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public ReferenceTokenGenerator referenceTokenGenerator() {
        return new ReferenceTokenGenerator();
    }

    @Bean
    public LifecycleRegistry lifecycleRegistry() {
        return new LifecycleRegistry(applicationName);
    }

    @Bean
    public OpenAPI insuranceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Insurance Policy & Claims Management API (JFS-22)")
                        .version("v1")
                        .description("Modules 1-8 Enterprise Java & Spring Boot REST API with Stateless JWT Auth, Data JPA, Validation, and OpenAPI 3.0."))
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new Components().addSecuritySchemes(
                        "BearerAuth",
                        new SecurityScheme()
                                .name("BearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                ));
    }

    public static class ReferenceTokenGenerator {
        private static final AtomicInteger COUNTER = new AtomicInteger(1000);

        public String nextCode(String prefix) {
            return prefix + "-" + COUNTER.incrementAndGet();
        }
    }

    public static class LifecycleRegistry {
        private final String appName;
        private boolean initialized;

        public LifecycleRegistry(String appName) {
            this.appName = appName;
        }

        @PostConstruct
        public void onInit() {
            this.initialized = true;
        }

        @PreDestroy
        public void onShutdown() {
            this.initialized = false;
        }

        public String getAppName() {
            return appName;
        }

        public boolean isInitialized() {
            return initialized;
        }
    }
}
