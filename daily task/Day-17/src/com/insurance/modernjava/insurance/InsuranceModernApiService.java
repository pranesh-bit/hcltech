package com.insurance.modernjava.insurance;

/**
 * Exhaustive pattern-matching switch expressions and Text Block notification templates
 * for the Insurance Policy & Claims Management System.
 */
public final class InsuranceModernApiService {

    private InsuranceModernApiService() {
    }

    /**
     * Evaluates claim workflow state cleanly using an exhaustive Java 21 pattern-matching switch.
     */
    public static String summarizeClaimState(ClaimWorkflowState state) {
        return switch (state) {
            case ClaimWorkflowState.Submitted s ->
                    "Claim %s submitted for INR %s — awaiting officer assignment"
                            .formatted(s.claimNumber(), s.requestedAmount());
            case ClaimWorkflowState.UnderReview r ->
                    "Claim %s is under review by Claims Officer %s"
                            .formatted(r.claimNumber(), r.officerName());
            case ClaimWorkflowState.Approved a ->
                    "Claim %s APPROVED for INR %s by %s — ready for settlement"
                            .formatted(a.claimNumber(), a.approvedAmount(), a.officerName());
            case ClaimWorkflowState.PartiallyApproved p ->
                    "Claim %s PARTIALLY APPROVED for INR %s (of INR %s) — %s"
                            .formatted(p.claimNumber(), p.approvedAmount(), p.requestedAmount(), p.note());
            case ClaimWorkflowState.Rejected r ->
                    "Claim %s REJECTED — Reason: %s"
                            .formatted(r.claimNumber(), r.rejectionReason());
            case ClaimWorkflowState.Settled st ->
                    "Claim %s SETTLED for INR %s (Ref: %s)"
                            .formatted(st.claimNumber(), st.amountPaid(), st.paymentReference());
        };
    }

    public static boolean canProceedToSettlement(ClaimWorkflowState state) {
        return switch (state) {
            case ClaimWorkflowState.Approved a -> true;
            case ClaimWorkflowState.PartiallyApproved p -> true;
            case ClaimWorkflowState.Submitted s -> false;
            case ClaimWorkflowState.UnderReview r -> false;
            case ClaimWorkflowState.Rejected rej -> false;
            case ClaimWorkflowState.Settled st -> false;
        };
    }

    /**
     * Generates a Policyholder Claim Decision notification using a Text Block template.
     */
    public static String buildClaimNotificationEmail(PolicySummaryRecord policy, ClaimWorkflowState state) {
        String statusLine = summarizeClaimState(state);
        return """
                Subject: Insurance Claim Update — Policy %s
                --------------------------------------------------
                Dear %s,

                Here is the latest update on your %s policy (%s):
                  Status  : %s
                  Coverage: INR %s (Valid %s to %s)

                Thank you for choosing our Insurance Policy & Claims portal.
                """.formatted(
                policy.policyNumber(),
                policy.customerName(),
                policy.productCategory(),
                policy.policyNumber(),
                statusLine,
                policy.sumInsured(),
                policy.startDate(),
                policy.endDate()
        );
    }
}
