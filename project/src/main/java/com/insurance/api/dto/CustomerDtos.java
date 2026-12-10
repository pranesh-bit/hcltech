package com.insurance.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class CustomerDtos {

    private CustomerDtos() {}

    public record CreateCustomerRequest(
            @NotBlank(message = "Full name is required")
            @Size(max = 100, message = "Full name must not exceed 100 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Email must be valid")
            String email,

            @NotBlank(message = "Phone is required")
            @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone must contain 10-15 digits")
            String phone,

            @NotBlank(message = "Government ID is required")
            @Size(min = 5, max = 50, message = "Government ID must be 5-50 characters")
            String governmentId,

            @NotBlank(message = "City is required")
            @Size(max = 60, message = "City must not exceed 60 characters")
            String city
    ) {}

    public record CustomerResponse(
            Long id,
            String fullName,
            String maskedEmail,
            String city
    ) {}
}
