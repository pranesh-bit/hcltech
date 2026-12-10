package com.insurance.api.dto;

import com.insurance.api.validation.ValidPolicyNumber;
import com.insurance.model.ClaimPriority;
import com.insurance.model.ClaimStatus;
import com.insurance.model.SettlementStatus;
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

    public record SubmitClaimRequest(
            @NotBlank(message = "Policy number is required")
            @ValidPolicyNumber
            String policyNumber,

            @NotNull(message = "Claim amount is required")
            @Positive(message = "Claim amount must be positive")
            BigDecimal claimAmount,

            @NotBlank(message = "Description is required")
            @Size(max = 500, message = "Description must not exceed 500 characters")
            String description,

            @NotNull(message = "Incident date is required")
            @PastOrPresent(message = "Incident date cannot be in the future")
            LocalDate incidentDate,

            @NotNull(message = "Claim priority is required")
            ClaimPriority priority
    ) {}

    public record ClaimStageRequest(
            @NotNull(message = "Target claim status is required")
            ClaimStatus targetStatus,

            @Size(max = 500, message = "Remarks must not exceed 500 characters")
            String remarks
    ) {}

    public record ClaimDecisionRequest(
            @Positive(message = "Approved amount must be positive")
            BigDecimal approvedAmount,

            @NotBlank(message = "Decision reason is mandatory")
            @Size(max = 500, message = "Decision reason must not exceed 500 characters")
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
