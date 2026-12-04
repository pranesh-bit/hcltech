package com.insurance.modernjava.insurance;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Immutable DTO record replacing traditional verbose POJO boilerplate
 * with compact constructor validation for the Insurance Policy & Claims system.
 */
public record PolicySummaryRecord(
        String policyNumber,
        String customerName,
        String productCategory,
        BigDecimal sumInsured,
        BigDecimal premiumAmount,
        LocalDate startDate,
        LocalDate endDate
) {
    public PolicySummaryRecord {
        if (policyNumber == null || policyNumber.isBlank()) {
            throw new IllegalArgumentException("Policy number must not be blank");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        if (sumInsured == null || sumInsured.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Sum insured must be positive");
        }
        if (premiumAmount == null || premiumAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Premium amount must be positive");
        }
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        policyNumber = policyNumber.strip();
        customerName = customerName.strip();
        productCategory = productCategory == null ? "GENERAL" : productCategory.strip().toUpperCase();
    }
}
