package com.insurance.model;

import com.insurance.constants.InsuranceConstants;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Itemized insurance quotation linking a policyholder and product with 18% GST and 30-day validity (FR2).
 */
public class Quote extends BaseEntity {

    private final String quoteId;
    private final Policyholder policyholder;
    private final InsuranceProduct product;
    private final double baseAndRiderPremium;
    private final double gstAmount;
    private final double totalQuotedPremium;
    private final LocalDateTime validUntil;
    private QuoteStatus status;

    public Quote(
            String quoteId,
            Policyholder policyholder,
            InsuranceProduct product,
            double baseAndRiderPremium,
            LocalDateTime validUntil
    ) {
        super(Objects.requireNonNull(quoteId, "Quote ID cannot be null").trim());
        if (quoteId.isBlank()) {
            throw new IllegalArgumentException("Quote ID cannot be blank");
        }
        if (baseAndRiderPremium <= 0) {
            throw new IllegalArgumentException("Quoted premium must be positive");
        }
        this.quoteId = quoteId.trim();
        this.policyholder = Objects.requireNonNull(policyholder, "Policyholder cannot be null");
        this.product = Objects.requireNonNull(product, "Insurance product cannot be null");
        this.baseAndRiderPremium = baseAndRiderPremium;
        this.gstAmount = Math.round(baseAndRiderPremium * InsuranceConstants.GST_TAX_RATE * 100.0) / 100.0;
        this.totalQuotedPremium = Math.round((baseAndRiderPremium + gstAmount) * 100.0) / 100.0;
        this.validUntil = Objects.requireNonNull(validUntil, "Quote validity timestamp cannot be null");
        this.status = QuoteStatus.GENERATED;
    }

    public String getQuoteId() { return quoteId; }
    public Policyholder getPolicyholder() { return policyholder; }
    public InsuranceProduct getProduct() { return product; }
    public double getBaseAndRiderPremium() { return baseAndRiderPremium; }
    public double getGstAmount() { return gstAmount; }
    public double getTotalQuotedPremium() { return totalQuotedPremium; }
    public LocalDateTime getValidUntil() { return validUntil; }
    public QuoteStatus getStatus() { return status; }

    public boolean isExpired(LocalDateTime now) {
        return validUntil.isBefore(Objects.requireNonNull(now, "Reference time cannot be null"));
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
        if (status == QuoteStatus.GENERATED) {
            this.status = QuoteStatus.EXPIRED;
        }
    }

    @Override
    public String toString() {
        return String.format("Quote[%s | Holder=%s | Product=%s | Base=INR %.2f | GST=INR %.2f | Total=INR %.2f | %s]",
                quoteId, policyholder.getName(), product.getName(), baseAndRiderPremium, gstAmount, totalQuotedPremium, status);
    }
}
