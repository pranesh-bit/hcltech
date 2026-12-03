package com.insurance.claims.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

/**
 * Health insurance product with optional critical-illness rider loading (10%).
 */
public class HealthInsuranceProduct extends InsuranceProduct {

    private static final BigDecimal CRITICAL_ILLNESS_MULTIPLIER = new BigDecimal("1.10");

    private final boolean includesCriticalIllnessRider;
    private final int cashlessHospitalCount;

    public HealthInsuranceProduct(
            String productId,
            String productName,
            String description,
            BigDecimal coverageLimit,
            BigDecimal basePremium,
            Set<String> coverageBenefits,
            boolean active,
            boolean includesCriticalIllnessRider,
            int cashlessHospitalCount
    ) {
        super(productId, productName, ProductType.HEALTH, description, coverageLimit, basePremium, coverageBenefits, active);
        if (cashlessHospitalCount < 0) {
            throw new IllegalArgumentException("Cashless hospital count cannot be negative");
        }
        this.includesCriticalIllnessRider = includesCriticalIllnessRider;
        this.cashlessHospitalCount = cashlessHospitalCount;
    }

    public boolean isIncludesCriticalIllnessRider() {
        return includesCriticalIllnessRider;
    }

    public int getCashlessHospitalCount() {
        return cashlessHospitalCount;
    }

    @Override
    public BigDecimal calculateAnnualPremium() {
        BigDecimal premium = getBasePremium();
        if (includesCriticalIllnessRider) {
            premium = premium.multiply(CRITICAL_ILLNESS_MULTIPLIER);
        }
        return premium.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean requiresUnderwritingReview() {
        return includesCriticalIllnessRider || getCoverageLimit().compareTo(new BigDecimal("1000000")) > 0;
    }
}
