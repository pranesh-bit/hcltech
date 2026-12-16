package com.hcl.assignment6.config;

import com.hcl.assignment6.entity.Student;
import com.hcl.assignment6.repository.StudentRepository;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class StudentConfig {

    @Bean
    public OpenAPI studentOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Assignment 6 — Student Management REST API")
                        .version("v1")
                        .description("Spring Boot REST API separating controller, service, repository, entity, DTO, Bean Validation, @ControllerAdvice, and OpenAPI 3.0."));
    }

    @Bean
    public CommandLineRunner seedStudents(StudentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Student("CSE2026-001", "Aarav Sharma", "aarav@college.edu", "CSE", 6, new BigDecimal("8.75")),
                        new Student("ECE2026-002", "Priya Nair", "priya@college.edu", "ECE", 4, new BigDecimal("9.10")),
                        new Student("IT2026-003", "Karthik Raja", "karthik@college.edu", "IT", 6, new BigDecimal("8.40"))
                ));
            }
        };
    }
}
