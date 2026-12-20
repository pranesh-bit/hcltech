package com.hcl.day31;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Day31OpenApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Day31OpenApiApplication.class, args);
    }

    @Bean
    public OpenAPI booksOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Day 31 — Books Catalog OpenAPI 3.0")
                        .version("v1")
                        .description("Code-first OpenAPI 3.0 specification with DTO examples and ProblemDetail error responses.")
                        .contact(new Contact().name("Pranesh").email("pranesh@example.com")));
    }
}
