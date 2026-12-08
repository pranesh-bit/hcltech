package com.insurance.exception;

/**
 * Checked exception thrown when a submitted or approved claim amount
 * exceeds the policy's remaining contractual coverage limit.
 */
public class CoverageLimitExceededException extends Exception {

    private final String policyNumber;
    private final double requestedAmount;
    private final double availableCoverage;

    public CoverageLimitExceededException(
            String message,
            String policyNumber,
            double requestedAmount,
            double availableCoverage
    ) {
        super(message);
        this.policyNumber = policyNumber;
        this.requestedAmount = requestedAmount;
        this.availableCoverage = availableCoverage;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public double getRequestedAmount() {
        return requestedAmount;
    }

    public double getAvailableCoverage() {
        return availableCoverage;
    }
}
