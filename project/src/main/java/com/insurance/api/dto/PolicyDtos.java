package com.insurance.api.dto;

import com.insurance.model.InstallmentStatus;
import com.insurance.model.PolicyStatus;
import com.insurance.model.ProductType;
import com.insurance.model.QuoteStatus;
import com.insurance.service.PolicyIssuanceService.InstallmentFrequency;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class PolicyDtos {

    private PolicyDtos() {}

    public record CreateQuoteRequest(
            @NotNull(message = "Customer ID is required")
            Long customerId,

            @NotBlank(message = "Product code is required")
            String productCode
    ) {}

    public record QuoteResponse(
            Long id,
            String quoteCode,
            Long customerId,
            String customerName,
            String productCode,
            String productName,
            BigDecimal quotedPremium,
            QuoteStatus status,
            LocalDateTime validUntil
    ) {}

    public record IssuePolicyRequest(
            @NotBlank(message = "Quote code is required")
            String quoteCode,

            @NotNull(message = "Start date is required")
            @FutureOrPresent(message = "Policy start date cannot be in the past")
            LocalDate startDate,

            @Min(value = 1, message = "Policy term must be at least 1 year")
            int termYears,

            @NotNull(message = "Installment frequency is required")
            InstallmentFrequency frequency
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

    public record InstallmentResponse(
            Long id,
            String policyNumber,
            int installmentNumber,
            LocalDate dueDate,
            BigDecimal amount,
            InstallmentStatus status,
            String paymentReference,
            LocalDateTime paidAt
    ) {}
}
