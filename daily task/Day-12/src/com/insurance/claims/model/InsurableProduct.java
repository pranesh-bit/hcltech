package com.insurance.claims.model;

import java.math.BigDecimal;

/**
 * Contract for insurable products supporting polymorphic premium calculation
 * and underwriting review checks.
 */
public interface InsurableProduct {

    String getProductName();

    ProductType getProductType();

    BigDecimal getCoverageLimit();

    BigDecimal calculateAnnualPremium();

    boolean requiresUnderwritingReview();
}
