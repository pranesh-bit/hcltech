package com.insurance.model;

/**
 * Health insurance catalog product with optional critical-illness rider (+10%).
 */
public class HealthInsuranceProduct extends InsuranceProduct {

    private final boolean includesCriticalIllnessRider;
    private final int insuredMembersCount;

    public HealthInsuranceProduct(
            String productCode,
            String name,
            double sumInsured,
            double baseAnnualPremium,
            boolean includesCriticalIllnessRider,
            int insuredMembersCount
    ) {
        super(productCode, name, "HEALTH", sumInsured, baseAnnualPremium);
        if (insuredMembersCount <= 0) {
            throw new IllegalArgumentException("Insured members count must be positive");
        }
        this.includesCriticalIllnessRider = includesCriticalIllnessRider;
        this.insuredMembersCount = insuredMembersCount;
        addBenefit("Cashless Hospitalization");
        if (includesCriticalIllnessRider) {
            addBenefit("Critical Illness Rider");
        }
    }

    public boolean isIncludesCriticalIllnessRider() {
        return includesCriticalIllnessRider;
    }

    public int getInsuredMembersCount() {
        return insuredMembersCount;
    }

    @Override
    public double calculateAnnualPremium() {
        double riderMultiplier = includesCriticalIllnessRider ? 1.10 : 1.0;
        double familyFactor = 1.0 + Math.max(0, insuredMembersCount - 1) * 0.15;
        return getBaseAnnualPremium() * riderMultiplier * familyFactor;
    }
}
