package com.insurance.claims.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

/**
 * Motor insurance product with optional zero-depreciation add-on surcharge (15%).
 */
public class MotorInsuranceProduct extends InsuranceProduct {

    private static final BigDecimal ZERO_DEP_MULTIPLIER = new BigDecimal("1.15");

    private final String vehicleSegment;
    private final boolean zeroDepreciationCover;

    public MotorInsuranceProduct(
            String productId,
            String productName,
            String description,
            BigDecimal coverageLimit,
            BigDecimal basePremium,
            Set<String> coverageBenefits,
            boolean active,
            String vehicleSegment,
            boolean zeroDepreciationCover
    ) {
        super(productId, productName, ProductType.MOTOR, description, coverageLimit, basePremium, coverageBenefits, active);
        this.vehicleSegment = vehicleSegment == null ? "FOUR_WHEELER" : vehicleSegment.trim();
        this.zeroDepreciationCover = zeroDepreciationCover;
    }

    public String getVehicleSegment() {
        return vehicleSegment;
    }

    public boolean isZeroDepreciationCover() {
        return zeroDepreciationCover;
    }

    @Override
    public BigDecimal calculateAnnualPremium() {
        BigDecimal premium = getBasePremium();
        if (zeroDepreciationCover) {
            premium = premium.multiply(ZERO_DEP_MULTIPLIER);
        }
        return premium.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean requiresUnderwritingReview() {
        return zeroDepreciationCover && getCoverageLimit().compareTo(new BigDecimal("1500000")) >= 0;
    }
}
