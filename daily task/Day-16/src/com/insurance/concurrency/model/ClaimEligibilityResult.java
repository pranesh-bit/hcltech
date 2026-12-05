package com.insurance.concurrency.model;

import java.math.BigDecimal;

/**
 * Insurance claim pre-check result produced by combining parallel policy and coverage lookups.
 */
public record ClaimEligibilityResult(
        String policyNumber,
        boolean policyActiveOnIncidentDate,
        BigDecimal remainingCoverage,
        boolean eligibleForClaimAmount,
        String summary,
        long elapsedMs
) {
}
