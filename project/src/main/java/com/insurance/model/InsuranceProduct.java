package com.insurance.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * InsuranceProduct
 * 
 * Domain model representing an insurance product catalog offering.
 */
public class InsuranceProduct extends BaseEntity implements InsurableProduct {

    private final String productCode;
    private final String name;
    private final String category; // HEALTH, MOTOR, LIFE
    private double sumInsured;
    private double baseAnnualPremium;
    private String terms;
    private final Set<String> benefits = new HashSet<>();

    public InsuranceProduct(String productCode, String name, String category, double sumInsured, double baseAnnualPremium) {
        super(Objects.requireNonNull(productCode, "Product code cannot be null").trim());
        if (productCode.isBlank()) {
            throw new IllegalArgumentException("Product code cannot be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
        if (sumInsured <= 0 || baseAnnualPremium <= 0) {
            throw new IllegalArgumentException("Sum insured and base annual premium must be greater than zero");
        }
        this.productCode = productCode.trim();
        this.name = name.trim();
        this.category = Objects.requireNonNull(category, "Category cannot be null").trim().toUpperCase();
        this.sumInsured = sumInsured;
        this.baseAnnualPremium = baseAnnualPremium;
        this.terms = String.format("Standard %s coverage up to INR %.2f", this.category, sumInsured);
    }

    @Override
    public String getProductCode() { return productCode; }

    @Override
    public String getName() { return name; }

    @Override
    public String getCategory() { return category; }

    public ProductType getProductType() { return ProductType.fromString(category); }

    @Override
    public double getSumInsured() { return sumInsured; }

    public void setSumInsured(double sumInsured) {
        if (sumInsured <= 0) {
            throw new IllegalArgumentException("Sum insured must be greater than zero");
        }
        this.sumInsured = sumInsured;
    }

    @Override
    public double getBaseAnnualPremium() { return baseAnnualPremium; }

    public void setBaseAnnualPremium(double baseAnnualPremium) {
        if (baseAnnualPremium <= 0) {
            throw new IllegalArgumentException("Base annual premium must be greater than zero");
        }
        this.baseAnnualPremium = baseAnnualPremium;
    }

    public String getTerms() { return terms; }
    public void setTerms(String terms) { this.terms = terms; }

    public void addBenefit(String benefit) {
        if (benefit != null && !benefit.isBlank()) {
            benefits.add(benefit.trim());
        }
    }

    public Set<String> getBenefits() {
        return Collections.unmodifiableSet(benefits);
    }

    @Override
    public double calculateAnnualPremium() {
        return baseAnnualPremium;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InsuranceProduct that = (InsuranceProduct) o;
        return Objects.equals(productCode, that.productCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productCode);
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - Category: %s | Sum Insured: INR %.2f | Base: INR %.2f",
                name, productCode, category, sumInsured, baseAnnualPremium);
    }
}
