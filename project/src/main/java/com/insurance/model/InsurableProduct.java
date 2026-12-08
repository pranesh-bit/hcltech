package com.insurance.model;

/**
 * Contract for insurable catalog offerings supporting polymorphic premium calculation.
 */
public interface InsurableProduct {

    String getProductCode();

    String getName();

    String getCategory();

    double getSumInsured();

    double getBaseAnnualPremium();

    /**
     * Calculates the annual premium before GST, applying category-specific riders/rules.
     */
    double calculateAnnualPremium();
}
