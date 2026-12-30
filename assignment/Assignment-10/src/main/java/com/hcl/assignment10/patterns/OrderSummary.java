package com.hcl.assignment10.patterns;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Builder Pattern: constructs an immutable OrderSummary cleanly when fields like couponCode are optional.
 */
public final class OrderSummary {

    private final String orderId;
    private final String recipient;
    private final BigDecimal grossAmount;
    private final BigDecimal finalAmount;
    private final String couponCode;

    private OrderSummary(Builder builder) {
        this.orderId = Objects.requireNonNull(builder.orderId, "orderId is required");
        this.recipient = Objects.requireNonNull(builder.recipient, "recipient is required");
        this.grossAmount = Objects.requireNonNull(builder.grossAmount, "grossAmount is required");
        this.finalAmount = Objects.requireNonNull(builder.finalAmount, "finalAmount is required");
        this.couponCode = builder.couponCode;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getOrderId() { return orderId; }
    public String getRecipient() { return recipient; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public BigDecimal getFinalAmount() { return finalAmount; }
    public String getCouponCode() { return couponCode; }

    public static final class Builder {
        private String orderId;
        private String recipient;
        private BigDecimal grossAmount;
        private BigDecimal finalAmount;
        private String couponCode;

        public Builder orderId(String orderId) { this.orderId = orderId; return this; }
        public Builder recipient(String recipient) { this.recipient = recipient; return this; }
        public Builder grossAmount(BigDecimal grossAmount) { this.grossAmount = grossAmount; return this; }
        public Builder finalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; return this; }
        public Builder couponCode(String couponCode) { this.couponCode = couponCode; return this; }

        public OrderSummary build() {
            return new OrderSummary(this);
        }
    }
}
