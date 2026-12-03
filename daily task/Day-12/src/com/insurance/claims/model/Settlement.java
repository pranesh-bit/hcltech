package com.insurance.claims.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Settlement payout record associated with an approved or partially approved claim.
 */
public class Settlement extends BaseEntity<String> {

    private final String claimId;
    private final BigDecimal amountPaid;
    private final LocalDateTime paymentDate;
    private final String paymentReference;
    private final SettlementStatus status;

    public Settlement(
            String settlementId,
            String claimId,
            BigDecimal amountPaid,
            String paymentReference,
            SettlementStatus status
    ) {
        super(settlementId);
        this.claimId = Objects.requireNonNull(claimId, "Claim ID cannot be null");
        this.amountPaid = Objects.requireNonNull(amountPaid, "Settlement amount cannot be null");
        if (amountPaid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Settlement amount must be positive");
        }
        if (paymentReference == null || paymentReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment reference cannot be blank");
        }
        this.paymentDate = LocalDateTime.now();
        this.paymentReference = paymentReference.trim();
        this.status = Objects.requireNonNull(status, "Settlement status cannot be null");
    }

    public String getClaimId() {
        return claimId;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public SettlementStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return String.format("Settlement[%s | Claim=%s | Paid=INR %s | Ref=%s | Status=%s]",
                getId(), claimId, amountPaid, paymentReference, status);
    }
}
