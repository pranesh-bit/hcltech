package com.insurance.api.dto;

import com.insurance.model.PolicyStatus;
import com.insurance.model.ProductType;
import com.insurance.model.QuoteStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class PolicyDtos {

    private PolicyDtos() {}

    @Schema(description = "Request payload to calculate and generate an insurance quote")
    public record CreateQuoteRequest(
            @NotNull(message = "Customer ID is required")
            @Schema(example = "1")
            Long customerId,

            @NotBlank(message = "Product code is required")
            @Schema(example = "HLT-STD-500")
            String productCode,

            @NotNull(message = "Requested sum insured is required")
            @Positive(message = "Requested sum insured must be positive")
            @Schema(example = "250000.00")
            BigDecimal requestedSumInsured
    ) {}

    public record QuoteResponse(
            Long id,
            String quoteCode,
            Long customerId,
            String customerName,
            String productCode,
            String productName,
            BigDecimal requestedSumInsured,
            BigDecimal quotedPremium,
            QuoteStatus status,
            LocalDateTime createdAt,
            LocalDateTime validUntil
    ) {}

    public record IssuePolicyRequest(
            @NotBlank(message = "Quote code is required")
            String quoteCode,

            @FutureOrPresent(message = "Policy start date cannot be in the past")
            LocalDate startDate
    ) {}

    public record PolicyResponse(
            Long id,
            String policyNumber,
            String quoteCode,
            Long customerId,
            String customerName,
            String productCode,
            ProductType productType,
            BigDecimal sumInsured,
            BigDecimal remainingCoverage,
            BigDecimal premiumAmount,
            LocalDate startDate,
            LocalDate endDate,
            PolicyStatus status
    ) {}
}
