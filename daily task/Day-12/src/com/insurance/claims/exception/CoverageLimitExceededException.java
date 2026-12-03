package com.insurance.claims.exception;

import java.math.BigDecimal;

/**
 * Checked exception thrown when a claim amount or approval exceeds the policy's
 * remaining eligible coverage ({@code sumInsured - previouslySettledEligibleAmounts}).
 */
public class CoverageLimitExceededException extends Exception {

    private final String policyNumber;
    private final BigDecimal requestedAmount;
    private final BigDecimal availableCoverage;

    public CoverageLimitExceededException(
            String message,
            String policyNumber,
            BigDecimal requestedAmount,
            BigDecimal availableCoverage
    ) {
        super(message);
        this.policyNumber = policyNumber;
        this.requestedAmount = requestedAmount;
        this.availableCoverage = availableCoverage;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public BigDecimal getAvailableCoverage() {
        return availableCoverage;
    }
}
