package com.insurance.service;

import com.insurance.model.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Day 17 Integration — Java 9-21 Modern APIs:
 * Exhaustive pattern-matching {@code switch} expressions over sealed {@link ClaimWorkflowState},
 * Text Block notification templates, and immutable factory collections ({@code List.of}, {@code Set.of}, {@code Map.of}).
 */
public final class InsuranceModernApiService {

    public static final List<String> SUPPORTED_CATEGORIES = List.of("HEALTH", "MOTOR", "LIFE");
    public static final Set<String> TERMINAL_CLAIM_STATUSES = Set.of("REJECTED", "SETTLED");
    public static final Map<String, String> CATEGORY_SLA_HOURS = Map.of(
            "HEALTH", "24h Cashless Pre-Auth",
            "MOTOR", "48h Surveyor Inspection",
            "LIFE", "72h Nominee Verification"
    );

    private InsuranceModernApiService() {
    }

    /**
     * Converts a mutable {@link InsuranceClaim} entity into an immutable Java 21 {@link ClaimWorkflowState}.
     */
    public static ClaimWorkflowState toWorkflowState(
            InsuranceClaim claim,
            String officerName,
            String paymentReference
    ) {
        Objects.requireNonNull(claim, "Claim cannot be null");
        String officer = (officerName == null || officerName.isBlank()) ? "Assigned Officer" : officerName.strip();
        BigDecimal requested = BigDecimal.valueOf(claim.getClaimAmount());
        BigDecimal approved = BigDecimal.valueOf(claim.getApprovedAmount());

        return switch (claim.getStatus()) {
            case SUBMITTED -> new ClaimWorkflowState.Submitted(claim.getClaimNumber(), requested);
            case UNDER_VERIFICATION -> new ClaimWorkflowState.UnderVerification(claim.getClaimNumber(), officer);
            case MORE_INFO_REQUIRED -> new ClaimWorkflowState.MoreInfoRequired(
                    claim.getClaimNumber(), "Additional incident verification documents requested");
            case UNDER_ASSESSMENT -> new ClaimWorkflowState.UnderAssessment(claim.getClaimNumber(), officer);
            case PENDING_DECISION -> {
                double eligible = claim.getAssessment() != null
                        ? claim.getAssessment().getNetEligibleAmount()
                        : claim.getClaimAmount();
                yield new ClaimWorkflowState.PendingDecision(claim.getClaimNumber(), BigDecimal.valueOf(eligible));
            }
            case APPROVED -> new ClaimWorkflowState.Approved(claim.getClaimNumber(), approved, officer);
            case PARTIALLY_APPROVED -> new ClaimWorkflowState.PartiallyApproved(
                    claim.getClaimNumber(), requested, approved, claim.getDecisionReason());
            case REJECTED -> new ClaimWorkflowState.Rejected(
                    claim.getClaimNumber(),
                    claim.getDecisionReason().isBlank() ? "Rejected per policy terms" : claim.getDecisionReason());
            case SETTLED -> new ClaimWorkflowState.Settled(
                    claim.getClaimNumber(),
                    approved,
                    paymentReference == null ? "SET-PAY-PENDING" : paymentReference);
        };
    }

    /**
     * Evaluates claim workflow state cleanly using an exhaustive Java 21 pattern-matching switch.
     */
    public static String summarizeClaimState(ClaimWorkflowState state) {
        return switch (state) {
            case ClaimWorkflowState.Submitted s ->
                    "Claim %s submitted for INR %s — awaiting verification"
                            .formatted(s.claimNumber(), s.requestedAmount());
            case ClaimWorkflowState.UnderVerification uv ->
                    "Claim %s is under verification by %s"
                            .formatted(uv.claimNumber(), uv.officerName());
            case ClaimWorkflowState.MoreInfoRequired mi ->
                    "Claim %s requires more info — %s"
                            .formatted(mi.claimNumber(), mi.missingDocumentsNote());
            case ClaimWorkflowState.UnderAssessment ua ->
                    "Claim %s is under damage assessment by %s"
                            .formatted(ua.claimNumber(), ua.officerName());
            case ClaimWorkflowState.PendingDecision pd ->
                    "Claim %s is pending final decision (Net Eligible: INR %s)"
                            .formatted(pd.claimNumber(), pd.eligibleAmount());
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
            case ClaimWorkflowState.UnderVerification uv -> false;
            case ClaimWorkflowState.MoreInfoRequired mi -> false;
            case ClaimWorkflowState.UnderAssessment ua -> false;
            case ClaimWorkflowState.PendingDecision pd -> false;
            case ClaimWorkflowState.Rejected rej -> false;
            case ClaimWorkflowState.Settled st -> false;
        };
    }

    /**
     * Generates a Policyholder Claim Decision notification using a Java Text Block template.
     */
    public static String buildClaimNotificationEmail(PolicySummaryRecord policy, ClaimWorkflowState state) {
        String statusLine = summarizeClaimState(state);
        String slaNote = CATEGORY_SLA_HOURS.getOrDefault(policy.productCategory(), "Standard SLA");
        return """
                Subject: Insurance Claim Update — Policy %s
                --------------------------------------------------
                Dear %s,

                Here is the latest update on your %s policy (%s):
                  Status  : %s
                  Coverage: INR %s (Valid %s to %s)
                  SLA Tier: %s

                Thank you for choosing our Insurance Policy & Claims portal.
                """.formatted(
                policy.policyNumber(),
                policy.customerName(),
                policy.productCategory(),
                policy.policyNumber(),
                statusLine,
                policy.sumInsured(),
                policy.startDate(),
                policy.endDate(),
                slaNote
        );
    }
}
