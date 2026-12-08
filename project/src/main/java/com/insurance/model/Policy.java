package com.insurance.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Policy
 * 
 * Domain model representing an issued insurance policy contract.
 * Preserves an immutable snapshot of product terms and tracks remaining coverage.
 */
public class Policy extends BaseEntity {

    private final String policyNumber;
    private final String quoteId;
    private final Policyholder policyholder;
    private final InsuranceProduct product;
    private final String productNameSnapshot;
    private final String productCategorySnapshot;
    private final double totalCoverageAmount;
    private double remainingCoverage;
    private final double annualPremium;
    private final LocalDate startDate;
    private LocalDate endDate;
    private String status; // ACTIVE, EXPIRED, CANCELLED
    private boolean premiumPaid;

    public Policy(String policyNumber, Policyholder policyholder, InsuranceProduct product,
                  double coverageAmount, double annualPremium, LocalDate startDate, LocalDate endDate) {
        this(policyNumber, "DIRECT", policyholder, product, coverageAmount, annualPremium, startDate, endDate);
    }

    public Policy(String policyNumber, String quoteId, Policyholder policyholder, InsuranceProduct product,
                  double coverageAmount, double annualPremium, LocalDate startDate, LocalDate endDate) {
        super(Objects.requireNonNull(policyNumber, "Policy number cannot be null").trim());
        if (policyNumber.isBlank()) {
            throw new IllegalArgumentException("Policy number cannot be blank");
        }
        this.policyNumber = policyNumber.trim();
        this.quoteId = quoteId == null ? "DIRECT" : quoteId.trim();
        this.policyholder = Objects.requireNonNull(policyholder, "Policyholder cannot be null");
        this.product = Objects.requireNonNull(product, "Product cannot be null");
        this.productNameSnapshot = product.getName();
        this.productCategorySnapshot = product.getCategory();
        if (coverageAmount <= 0 || annualPremium <= 0) {
            throw new IllegalArgumentException("Coverage amount and annual premium must be positive");
        }
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(endDate, "End date cannot be null");
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Policy end date must be after start date");
        }
        this.totalCoverageAmount = coverageAmount;
        this.remainingCoverage = coverageAmount;
        this.annualPremium = annualPremium;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = PolicyStatus.ACTIVE.name();
        this.premiumPaid = true;
    }

    public String getPolicyNumber() { return policyNumber; }
    public String getQuoteId() { return quoteId; }
    public Policyholder getPolicyholder() { return policyholder; }
    public InsuranceProduct getProduct() { return product; }
    public String getProductNameSnapshot() { return productNameSnapshot; }
    public String getProductCategorySnapshot() { return productCategorySnapshot; }
    public double getTotalCoverageAmount() { return totalCoverageAmount; }
    public double getRemainingCoverage() { return remainingCoverage; }
    public double getAnnualPremium() { return annualPremium; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getStatus() { return status; }
    public PolicyStatus getPolicyStatus() { return PolicyStatus.valueOf(status); }
    public void setStatus(String status) { this.status = Objects.requireNonNull(status).trim().toUpperCase(); }
    public void setPolicyStatus(PolicyStatus policyStatus) { this.status = Objects.requireNonNull(policyStatus).name(); }
    public boolean isPremiumPaid() { return premiumPaid; }
    public void setPremiumPaid(boolean premiumPaid) { this.premiumPaid = premiumPaid; }

    /**
     * Checks if incident date is covered under the policy validity period.
     */
    public boolean coversIncidentDate(LocalDate incidentDate) {
        if (incidentDate == null) return false;
        return !incidentDate.isBefore(startDate) && !incidentDate.isAfter(endDate);
    }

    /**
     * Checks whether the policy is ACTIVE and covers the given incident date (inclusive).
     */
    public boolean isActiveOn(LocalDate incidentDate) {
        return PolicyStatus.ACTIVE.name().equalsIgnoreCase(status) && coversIncidentDate(incidentDate);
    }

    /**
     * Renews the policy term by the requested number of years unless cancelled.
     */
    public void renewForYears(int years) {
        if (years <= 0) {
            throw new IllegalArgumentException("Renewal term must be positive");
        }
        if (PolicyStatus.CANCELLED.name().equalsIgnoreCase(status)) {
            throw new IllegalStateException("Cancelled policy cannot be renewed: " + policyNumber);
        }
        this.endDate = this.endDate.plusYears(years);
        this.status = PolicyStatus.ACTIVE.name();
    }

    /**
     * Atomically deducts approved claim amount from remaining coverage.
     */
    public boolean deductCoverage(double amount) {
        if (amount <= 0 || amount > remainingCoverage) {
            return false;
        }
        this.remainingCoverage -= amount;
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Policy policy = (Policy) o;
        return Objects.equals(policyNumber, policy.policyNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(policyNumber);
    }

    @Override
    public String toString() {
        return String.format("Policy [%s] - %s | Holder: %s | Remaining Cov: INR %.2f / %.2f | Status: %s",
                policyNumber, product.getName(), policyholder.getName(), remainingCoverage, totalCoverageAmount, status);
    }
}
