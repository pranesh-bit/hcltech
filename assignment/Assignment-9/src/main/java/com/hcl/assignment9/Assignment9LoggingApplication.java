package com.hcl.assignment9;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class Assignment9LoggingApplication {

    private static final Logger log = LoggerFactory.getLogger(Assignment9LoggingApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(Assignment9LoggingApplication.class, args);
    }

    @Bean
    CommandLineRunner startupLogger(Environment env) {
        return args -> log.info("Application started name={} port={}",
                env.getProperty("spring.application.name", "assignment9"),
                env.getProperty("server.port", "8089"));
    }
}
