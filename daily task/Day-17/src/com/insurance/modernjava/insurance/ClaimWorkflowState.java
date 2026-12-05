package com.insurance.modernjava.insurance;

import java.math.BigDecimal;

/**
 * Sealed workflow status model for Insurance Claims, pairing each lifecycle state
 * with its state-specific payload via records.
 */
public sealed interface ClaimWorkflowState
        permits ClaimWorkflowState.Submitted,
                ClaimWorkflowState.UnderReview,
                ClaimWorkflowState.Approved,
                ClaimWorkflowState.PartiallyApproved,
                ClaimWorkflowState.Rejected,
                ClaimWorkflowState.Settled {

    record Submitted(String claimNumber, BigDecimal requestedAmount) implements ClaimWorkflowState {}

    record UnderReview(String claimNumber, String officerName) implements ClaimWorkflowState {}

    record Approved(String claimNumber, BigDecimal approvedAmount, String officerName) implements ClaimWorkflowState {}

    record PartiallyApproved(String claimNumber, BigDecimal requestedAmount, BigDecimal approvedAmount, String note)
            implements ClaimWorkflowState {}

    record Rejected(String claimNumber, String rejectionReason) implements ClaimWorkflowState {
        public Rejected {
            if (rejectionReason == null || rejectionReason.isBlank()) {
                throw new IllegalArgumentException("Rejection reason is mandatory");
            }
            rejectionReason = rejectionReason.strip();
        }
    }

    record Settled(String claimNumber, BigDecimal amountPaid, String paymentReference) implements ClaimWorkflowState {}
}
