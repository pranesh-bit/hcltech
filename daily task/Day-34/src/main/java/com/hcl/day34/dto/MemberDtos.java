package com.hcl.day34.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class MemberDtos {

    private MemberDtos() {}

    public record CreateMemberRequest(
            @NotBlank(message = "Full name is required")
            @Size(max = 100)
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Valid email is required")
            String email,

            @NotBlank(message = "Membership tier is required")
            @Pattern(regexp = "STANDARD|PREMIUM", message = "Tier must be STANDARD or PREMIUM")
            String membershipTier
    ) {}

    public record MemberResponse(Long id, String fullName, String email, String membershipTier) {}
}
