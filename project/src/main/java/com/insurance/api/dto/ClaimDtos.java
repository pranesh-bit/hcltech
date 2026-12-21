package com.insurance.api.dto;

import com.insurance.api.validation.ValidPolicyNumber;
import com.insurance.model.ClaimPriority;
import com.insurance.model.ClaimStatus;
import com.insurance.model.SettlementStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ClaimDtos {

    private ClaimDtos() {}

    @Schema(description = "Request payload to submit an insurance claim against an active policy")
    public record SubmitClaimRequest(
            @NotBlank(message = "Policy number is required")
            @ValidPolicyNumber
            @Schema(example = "POL-HLT-1001")
            String policyNumber,

            @NotNull(message = "Claim amount is required")
            @Positive(message = "Claim amount must be positive")
            @Schema(example = "50000.00")
            BigDecimal claimAmount,

            @NotBlank(message = "Description is required")
            @Size(max = 500, message = "Description must not exceed 500 characters")
            @Schema(example = "Emergency hospitalization expenses")
            String description,

            @NotNull(message = "Incident date is required")
            @PastOrPresent(message = "Incident date cannot be in the future")
            @Schema(example = "2026-12-16")
            LocalDate incidentDate,

            @Schema(example = "NORMAL")
            ClaimPriority priority
    ) {}

    @Schema(description = "Request payload to approve an UNDER_REVIEW claim")
    public record ApproveClaimRequest(
            @NotNull(message = "Approved amount is required")
            @Positive(message = "Approved amount must be positive")
            @Schema(example = "40000.00")
            BigDecimal approvedAmount,

            @NotBlank(message = "Decision reason is mandatory")
            @Size(max = 500, message = "Decision reason must not exceed 500 characters")
            @Schema(example = "Approved after standard deductible")
            String reason
    ) {}

    @Schema(description = "Request payload to reject a SUBMITTED or UNDER_REVIEW claim")
    public record RejectClaimRequest(
            @NotBlank(message = "Rejection reason is mandatory")
            @Size(max = 500, message = "Rejection reason must not exceed 500 characters")
            @Schema(example = "Excluded under policy waiting period")
            String reason
    ) {}

    public record ClaimResponse(
            Long id,
            String claimNumber,
            String policyNumber,
            String productCategory,
            BigDecimal claimAmount,
            BigDecimal approvedAmount,
            String description,
            LocalDate incidentDate,
            ClaimPriority priority,
            ClaimStatus status,
            String decisionReason,
            LocalDateTime createdAt
    ) {}

    public record SettlementResponse(
            Long id,
            String claimNumber,
            BigDecimal amountPaid,
            String paymentReference,
            LocalDateTime paymentDate,
            SettlementStatus status
    ) {}

    public record CategoryClaimsRatioResponse(
            String productType,
            long policyCount,
            BigDecimal totalPremiums,
            BigDecimal totalSettledClaims,
            double claimsRatioPercent
    ) {}
}
