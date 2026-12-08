package com.insurance.model;

/**
 * Life insurance catalog product with optional accidental death benefit rider (+INR 1,500) and smoker risk factor.
 */
public class LifeInsuranceProduct extends InsuranceProduct {

    private final boolean includesAccidentalRider;
    private final boolean smokerRisk;

    public LifeInsuranceProduct(
            String productCode,
            String name,
            double sumInsured,
            double baseAnnualPremium,
            boolean includesAccidentalRider,
            boolean smokerRisk
    ) {
        super(productCode, name, "LIFE", sumInsured, baseAnnualPremium);
        this.includesAccidentalRider = includesAccidentalRider;
        this.smokerRisk = smokerRisk;
        addBenefit("Guaranteed Death Benefit");
        if (includesAccidentalRider) {
            addBenefit("Accidental Death Rider");
        }
    }

    public boolean isIncludesAccidentalRider() {
        return includesAccidentalRider;
    }

    public boolean isSmokerRisk() {
        return smokerRisk;
    }

    @Override
    public double calculateAnnualPremium() {
        double smokerAdjusted = getBaseAnnualPremium() * (smokerRisk ? 1.25 : 1.0);
        return smokerAdjusted + (includesAccidentalRider ? 1500.0 : 0.0);
    }
}
