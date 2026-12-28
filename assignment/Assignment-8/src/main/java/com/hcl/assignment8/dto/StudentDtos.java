package com.hcl.assignment8.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request and response DTO records for student operations.
 */
public final class StudentDtos {

    private StudentDtos() {
    }

    public record CreateStudentRequest(
            @NotBlank(message = "Roll number is required")
            @Size(max = 30, message = "Roll number must not exceed 30 characters")
            String rollNumber,

            @NotBlank(message = "Full name is required")
            @Size(max = 100, message = "Full name must not exceed 100 characters")
            String fullName,

            @NotBlank(message = "Department is required")
            @Size(max = 60, message = "Department must not exceed 60 characters")
            String department,

            @Min(value = 0, message = "Marks must be at least 0")
            @Max(value = 100, message = "Marks must not exceed 100")
            int marks
    ) {
    }

    public record UpdateMarksRequest(
            @Min(value = 0, message = "Marks must be at least 0")
            @Max(value = 100, message = "Marks must not exceed 100")
            int marks
    ) {
    }

    public record StudentResponse(
            Long id,
            String rollNumber,
            String fullName,
            String department,
            int marks,
            String grade,
            boolean passed
    ) {
    }
}
