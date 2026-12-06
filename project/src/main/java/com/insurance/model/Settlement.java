package com.insurance.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Financial payout record created when an approved insurance claim is settled (FR8).
 */
public class Settlement extends BaseEntity {

    private final String claimNumber;
    private final double amountPaid;
    private final String paymentReference;
    private final LocalDateTime paymentDate;
    private final SettlementStatus status;

    public Settlement(
            String settlementId,
            String claimNumber,
            double amountPaid,
            String paymentReference,
            SettlementStatus status
    ) {
        super(Objects.requireNonNull(settlementId, "Settlement ID cannot be null").trim());
        if (amountPaid <= 0) {
            throw new IllegalArgumentException("Settlement amount must be greater than zero");
        }
        if (paymentReference == null || paymentReference.isBlank()) {
            throw new IllegalArgumentException("Payment reference cannot be blank");
        }
        this.claimNumber = Objects.requireNonNull(claimNumber, "Claim number cannot be null").trim();
        this.amountPaid = amountPaid;
        this.paymentReference = paymentReference.trim();
        this.paymentDate = LocalDateTime.now();
        this.status = Objects.requireNonNull(status, "Settlement status cannot be null");
    }

    public String getClaimNumber() { return claimNumber; }
    public double getAmountPaid() { return amountPaid; }
    public String getPaymentReference() { return paymentReference; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public SettlementStatus getStatus() { return status; }

    @Override
    public String toString() {
        return String.format("Settlement[%s | Claim=%s | Paid=INR %.2f | Ref=%s | Status=%s]",
                getId(), claimNumber, amountPaid, paymentReference, status);
    }
}
