package com.hcl.assignment10.after;

import java.math.BigDecimal;

/**
 * Single Responsibility: validates order input only.
 */
public class OrderValidator {

    public void validate(String orderId, String recipient, BigDecimal amount) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID is required");
        }
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("Recipient is required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
