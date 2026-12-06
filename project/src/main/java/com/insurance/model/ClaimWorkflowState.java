package com.insurance.model;

import java.math.BigDecimal;

/**
 * Java 21 sealed workflow hierarchy pairing each claim lifecycle stage
 * with its stage-specific immutable record payload (Day 17).
 */
public sealed interface ClaimWorkflowState
        permits ClaimWorkflowState.Submitted,
                ClaimWorkflowState.UnderVerification,
                ClaimWorkflowState.MoreInfoRequired,
                ClaimWorkflowState.UnderAssessment,
                ClaimWorkflowState.PendingDecision,
                ClaimWorkflowState.Approved,
                ClaimWorkflowState.PartiallyApproved,
                ClaimWorkflowState.Rejected,
                ClaimWorkflowState.Settled {

    record Submitted(String claimNumber, BigDecimal requestedAmount) implements ClaimWorkflowState {}

    record UnderVerification(String claimNumber, String officerName) implements ClaimWorkflowState {}

    record MoreInfoRequired(String claimNumber, String missingDocumentsNote) implements ClaimWorkflowState {}

    record UnderAssessment(String claimNumber, String officerName) implements ClaimWorkflowState {}

    record PendingDecision(String claimNumber, BigDecimal eligibleAmount) implements ClaimWorkflowState {}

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
