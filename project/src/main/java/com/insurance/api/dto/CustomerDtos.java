package com.insurance.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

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

            @Size(max = 250, message = "Address must not exceed 250 characters")
            String address
    ) {}

    public record CustomerResponse(
            Long id,
            String fullName,
            String email,
            String phone,
            String address,
            LocalDateTime createdAt
    ) {}
}
