package com.insurance.claims.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Issued insurance policy contract generated from an accepted quote.
 */
public class Policy extends BaseEntity<String> {

    private final String policyNumber;
    private final String quoteId;
    private final User customer;
    private final InsuranceProduct product;
    private final BigDecimal sumInsured;
    private final BigDecimal premiumAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private PolicyStatus status;

    public Policy(
            String policyId,
            String policyNumber,
            String quoteId,
            User customer,
            InsuranceProduct product,
            BigDecimal sumInsured,
            BigDecimal premiumAmount,
            LocalDate startDate,
            LocalDate endDate
    ) {
        super(policyId);
        if (policyNumber == null || policyNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Policy number cannot be blank");
        }
        this.policyNumber = policyNumber.trim();
        this.quoteId = Objects.requireNonNull(quoteId, "Quote ID cannot be null");
        this.customer = Objects.requireNonNull(customer, "Customer cannot be null");
        this.product = Objects.requireNonNull(product, "Product cannot be null");
        this.sumInsured = Objects.requireNonNull(sumInsured, "Sum insured cannot be null");
        this.premiumAmount = Objects.requireNonNull(premiumAmount, "Premium amount cannot be null");
        this.startDate = Objects.requireNonNull(startDate, "Start date cannot be null");
        this.endDate = Objects.requireNonNull(endDate, "End date cannot be null");
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Policy end date must be after start date");
        }
        this.status = PolicyStatus.ACTIVE;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public String getQuoteId() {
        return quoteId;
    }

    public User getCustomer() {
        return customer;
    }

    public InsuranceProduct getProduct() {
        return product;
    }

    public BigDecimal getSumInsured() {
        return sumInsured;
    }

    public BigDecimal getPremiumAmount() {
        return premiumAmount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public PolicyStatus getStatus() {
        return status;
    }

    /**
     * Checks whether the policy was active and covers the given incident date (inclusive).
     */
    public boolean isActiveOn(LocalDate incidentDate) {
        if (incidentDate == null || status != PolicyStatus.ACTIVE) {
            return false;
        }
        return !incidentDate.isBefore(startDate) && !incidentDate.isAfter(endDate);
    }

    public void renewForYears(int years) {
        if (years <= 0) {
            throw new IllegalArgumentException("Renewal term must be positive");
        }
        if (status == PolicyStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled policy cannot be renewed: " + policyNumber);
        }
        this.endDate = this.endDate.plusYears(years);
        this.status = PolicyStatus.ACTIVE;
    }

    public void markExpired() {
        this.status = PolicyStatus.EXPIRED;
    }

    public void cancel() {
        this.status = PolicyStatus.CANCELLED;
    }

    @Override
    public String toString() {
        return String.format("Policy[%s | Holder=%s | Product=%s | SumInsured=INR %s | %s..%s | %s]",
                policyNumber, customer.getFullName(), product.getProductName(),
                sumInsured, startDate, endDate, status);
    }
}
