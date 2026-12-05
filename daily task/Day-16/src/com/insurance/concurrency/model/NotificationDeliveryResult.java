package com.insurance.concurrency.model;

/**
 * Delivery outcome for parallel policyholder notifications.
 */
public record NotificationDeliveryResult(
        String recipientEmail,
        String policyNumber,
        boolean delivered,
        String statusMessage
) {
}
