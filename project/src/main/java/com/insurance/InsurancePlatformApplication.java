package com.insurance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Module 6-8 — Spring Boot Application entry point for the Insurance Policy &amp; Claims Management System.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class InsurancePlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(InsurancePlatformApplication.class, args);
    }
}
