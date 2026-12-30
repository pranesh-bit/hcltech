package com.hcl.assignment10.before;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * BEFORE REFACTORING (Violates Single Responsibility & Dependency Inversion Principles):
 * 1. Input validation rules
 * 2. Database/storage access
 * 3. Direct email formatting & sending
 * Any change to validation, SQL/persistence, or email transport forces edits to this single class.
 */
public class LegacyOrderProcessor {

    private final Map<String, BigDecimal> fakeDatabaseTable = new HashMap<>();

    public void processOrder(String orderId, String customerEmail, BigDecimal amount) {
        // Responsibility 1: Validation
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID is required");
        }
        if (customerEmail == null || !customerEmail.contains("@")) {
            throw new IllegalArgumentException("Invalid customer email");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        // Responsibility 2: Persistence (coupled directly to concrete HashMap / DB logic)
        fakeDatabaseTable.put(orderId, amount);

        // Responsibility 3: Email sending (coupled directly to SMTP/email transport)
        System.out.println("SMTP SEND to=" + customerEmail + " body=Order " + orderId + " confirmed: " + amount);
    }
}
