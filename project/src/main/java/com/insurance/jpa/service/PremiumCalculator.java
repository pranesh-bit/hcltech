package com.insurance.jpa.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calculates quote premiums using the MVP proportional formula:
 * quotedPremium = basePremium * (requestedSumInsured / productCoverageLimit).
 */
@Service
public class PremiumCalculator {

    private static final int INTERMEDIATE_SCALE = 8;
    private static final int CURRENCY_SCALE = 2;

    /**
     * Computes the annual quoted premium from a product's base premium, coverage limit,
     * and the customer's requested sum insured.
     */
    public BigDecimal calculatePremium(
            BigDecimal basePremium,
            BigDecimal productCoverageLimit,
            BigDecimal requestedSumInsured
    ) {
        Objects.requireNonNull(basePremium, "Base premium is required");
        Objects.requireNonNull(productCoverageLimit, "Product coverage limit is required");
        Objects.requireNonNull(requestedSumInsured, "Requested sum insured is required");

        if (basePremium.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Base premium must be greater than zero");
        }
        if (productCoverageLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Product coverage limit must be greater than zero");
        }
        if (requestedSumInsured.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Requested sum insured must be greater than zero");
        }
        if (requestedSumInsured.compareTo(productCoverageLimit) > 0) {
            throw new IllegalArgumentException(String.format(
                    "Requested sum insured (%s) exceeds product coverage limit (%s)",
                    requestedSumInsured, productCoverageLimit));
        }

        BigDecimal ratio = requestedSumInsured.divide(
                productCoverageLimit, INTERMEDIATE_SCALE, RoundingMode.HALF_UP);
        return basePremium.multiply(ratio).setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
    }
}
