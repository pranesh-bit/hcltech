package com.insurance.claims.model;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Abstract base insurance product implementing common validation, encapsulation,
 * and unique benefit tags via {@code Set<String>}.
 */
public abstract class InsuranceProduct extends BaseEntity<String> implements InsurableProduct {

    private final String productName;
    private final ProductType productType;
    private final String description;
    private final BigDecimal coverageLimit;
    private final BigDecimal basePremium;
    private final Set<String> coverageBenefits;
    private boolean active;

    protected InsuranceProduct(
            String productId,
            String productName,
            ProductType productType,
            String description,
            BigDecimal coverageLimit,
            BigDecimal basePremium,
            Set<String> coverageBenefits,
            boolean active
    ) {
        super(productId);
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
        Objects.requireNonNull(productType, "Product type cannot be null");
        Objects.requireNonNull(coverageLimit, "Coverage limit cannot be null");
        Objects.requireNonNull(basePremium, "Base premium cannot be null");
        if (coverageLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Coverage limit must be positive");
        }
        if (basePremium.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Base premium must be positive");
        }
        this.productName = productName.trim();
        this.productType = productType;
        this.description = description == null ? "" : description.trim();
        this.coverageLimit = coverageLimit;
        this.basePremium = basePremium;
        this.coverageBenefits = coverageBenefits == null
                ? new HashSet<>()
                : new HashSet<>(coverageBenefits);
        this.active = active;
    }

    @Override
    public String getProductName() {
        return productName;
    }

    @Override
    public ProductType getProductType() {
        return productType;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public BigDecimal getCoverageLimit() {
        return coverageLimit;
    }

    public BigDecimal getBasePremium() {
        return basePremium;
    }

    public Set<String> getCoverageBenefits() {
        return Collections.unmodifiableSet(coverageBenefits);
    }

    public boolean isActive() {
        return active;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    @Override
    public String toString() {
        return String.format("%s [%s | %s | Coverage: INR %s | Base Premium: INR %s | Active: %s]",
                productName, getId(), productType, coverageLimit, basePremium, active);
    }
}
