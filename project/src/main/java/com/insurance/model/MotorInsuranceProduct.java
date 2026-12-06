package com.insurance.model;

/**
 * Motor insurance catalog product with optional zero-depreciation cover (+15%) and engine CC tiering.
 */
public class MotorInsuranceProduct extends InsuranceProduct {

    private final boolean zeroDepreciationCover;
    private final int engineCapacityCc;

    public MotorInsuranceProduct(
            String productCode,
            String name,
            double sumInsured,
            double baseAnnualPremium,
            boolean zeroDepreciationCover,
            int engineCapacityCc
    ) {
        super(productCode, name, "MOTOR", sumInsured, baseAnnualPremium);
        if (engineCapacityCc <= 0) {
            throw new IllegalArgumentException("Engine capacity CC must be positive");
        }
        this.zeroDepreciationCover = zeroDepreciationCover;
        this.engineCapacityCc = engineCapacityCc;
        addBenefit("Own Damage & Third-Party Liability");
        if (zeroDepreciationCover) {
            addBenefit("Zero Depreciation Cover");
        }
    }

    public boolean isZeroDepreciationCover() {
        return zeroDepreciationCover;
    }

    public int getEngineCapacityCc() {
        return engineCapacityCc;
    }

    @Override
    public double calculateAnnualPremium() {
        double depMultiplier = zeroDepreciationCover ? 1.15 : 1.0;
        double ccLoading = engineCapacityCc > 1500 ? 1.10 : 1.0;
        return getBaseAnnualPremium() * depMultiplier * ccLoading;
    }
}
