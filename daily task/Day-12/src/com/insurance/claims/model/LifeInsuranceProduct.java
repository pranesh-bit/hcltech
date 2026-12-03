package com.insurance.claims.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

/**
 * Life insurance product with fixed flat rider fee for accidental death benefit.
 */
public class LifeInsuranceProduct extends InsuranceProduct {

    private static final BigDecimal ACCIDENTAL_RIDER_FEE = new BigDecimal("1500.00");

    private final int policyTermYears;
    private final boolean includesAccidentalRider;

    public LifeInsuranceProduct(
            String productId,
            String productName,
            String description,
            BigDecimal coverageLimit,
            BigDecimal basePremium,
            Set<String> coverageBenefits,
            boolean active,
            int policyTermYears,
            boolean includesAccidentalRider
    ) {
        super(productId, productName, ProductType.LIFE, description, coverageLimit, basePremium, coverageBenefits, active);
        if (policyTermYears <= 0) {
            throw new IllegalArgumentException("Policy term years must be positive");
        }
        this.policyTermYears = policyTermYears;
        this.includesAccidentalRider = includesAccidentalRider;
    }

    public int getPolicyTermYears() {
        return policyTermYears;
    }

    public boolean isIncludesAccidentalRider() {
        return includesAccidentalRider;
    }

    @Override
    public BigDecimal calculateAnnualPremium() {
        BigDecimal premium = getBasePremium();
        if (includesAccidentalRider) {
            premium = premium.add(ACCIDENTAL_RIDER_FEE);
        }
        return premium.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean requiresUnderwritingReview() {
        return getCoverageLimit().compareTo(new BigDecimal("5000000")) >= 0;
    }
}
