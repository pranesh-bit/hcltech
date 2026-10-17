package com.insurance.claims.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Insurance quotation entity linking a customer and product with calculated premium and validity window.
 */
public class Quote extends BaseEntity<String> {

    private final User customer;
    private final InsuranceProduct product;
    private final BigDecimal quotedPremium;
    private final LocalDateTime validUntil;
    private QuoteStatus status;

    public Quote(
            String quoteId,
            User customer,
            InsuranceProduct product,
            BigDecimal quotedPremium,
            LocalDateTime validUntil
    ) {
        super(quoteId);
        this.customer = Objects.requireNonNull(customer, "Customer cannot be null");
        this.product = Objects.requireNonNull(product, "Product cannot be null");
        this.quotedPremium = Objects.requireNonNull(quotedPremium, "Quoted premium cannot be null");
        this.validUntil = Objects.requireNonNull(validUntil, "Quote validity timestamp cannot be null");
        if (quotedPremium.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quoted premium must be positive");
        }
        this.status = QuoteStatus.GENERATED;
    }

    public User getCustomer() {
        return customer;
    }

    public InsuranceProduct getProduct() {
        return product;
    }

    public BigDecimal getQuotedPremium() {
        return quotedPremium;
    }

    public LocalDateTime getValidUntil() {
        return validUntil;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public void accept() {
        if (status != QuoteStatus.GENERATED) {
            throw new IllegalStateException("Only GENERATED quotes can be accepted; current status: " + status);
        }
        this.status = QuoteStatus.ACCEPTED;
    }

    public void reject() {
        if (status != QuoteStatus.GENERATED) {
            throw new IllegalStateException("Only GENERATED quotes can be rejected; current status: " + status);
        }
        this.status = QuoteStatus.REJECTED;
    }

    public void markExpired() {
        this.status = QuoteStatus.EXPIRED;
    }

    @Override
    public String toString() {
        return String.format("Quote[%s | Customer=%s | Product=%s | Premium=INR %s | Status=%s]",
                getId(), customer.getId(), product.getId(), quotedPremium, status);
    }
}
