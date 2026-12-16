package com.hcl.assignment6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class StudentDtos {

    private StudentDtos() {
    }

    @Schema(description = "Request payload to create or replace a student record")
    public record CreateStudentRequest(
            @NotBlank(message = "Roll number is required")
            @Size(min = 3, max = 30, message = "Roll number must be 3-30 characters")
            @Schema(example = "CSE2026-004")
            String rollNumber,

            @NotBlank(message = "Full name is required")
            @Size(max = 100, message = "Full name must not exceed 100 characters")
            @Schema(example = "Divya Krishnan")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Email must be valid")
            @Schema(example = "divya.k@college.edu")
            String email,

            @NotBlank(message = "Department is required")
            @Size(max = 50, message = "Department must not exceed 50 characters")
            @Schema(example = "CSE")
            String department,

            @NotNull(message = "Semester is required")
            @Min(value = 1, message = "Semester must be at least 1")
            @Max(value = 8, message = "Semester must not exceed 8")
            @Schema(example = "6")
            Integer semester,

            @NotNull(message = "CGPA is required")
            @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
            @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10.0")
            @Schema(example = "8.95")
            BigDecimal cgpa
    ) {}

    @Schema(description = "Partial update payload for a student record")
    public record PatchStudentRequest(
            @Size(max = 100, message = "Full name must not exceed 100 characters")
            String fullName,

            @Email(message = "Email must be valid")
            String email,

            @Size(max = 50, message = "Department must not exceed 50 characters")
            String department,

            @Min(value = 1, message = "Semester must be at least 1")
            @Max(value = 8, message = "Semester must not exceed 8")
            Integer semester,

            @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
            @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10.0")
            BigDecimal cgpa,

            Boolean active
    ) {}

    @Schema(description = "Student record API response DTO")
    public record StudentResponse(
            Long id,
            String rollNumber,
            String fullName,
            String email,
            String department,
            int semester,
            BigDecimal cgpa,
            boolean active,
            LocalDateTime createdAt
    ) {}
}
