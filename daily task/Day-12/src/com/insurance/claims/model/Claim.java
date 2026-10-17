package com.insurance.claims.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Insurance claim submitted against an active policy.
 * Implements {@link Comparable} so Claims Officers process higher-priority claims first
 * in a {@link java.util.PriorityQueue}, with FIFO submission order as tie-breaker.
 */
public class Claim extends BaseEntity<String> implements Comparable<Claim> {

    private final String claimNumber;
    private final String policyId;
    private final BigDecimal claimAmount;
    private final String description;
    private final LocalDate incidentDate;
    private final ClaimPriority priority;

    private BigDecimal approvedAmount;
    private ClaimStatus status;
    private String decisionReason;

    public Claim(
            String claimId,
            String claimNumber,
            String policyId,
            BigDecimal claimAmount,
            String description,
            LocalDate incidentDate,
            ClaimPriority priority
    ) {
        super(claimId);
        if (claimNumber == null || claimNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim number cannot be blank");
        }
        this.claimNumber = claimNumber.trim();
        this.policyId = Objects.requireNonNull(policyId, "Policy ID cannot be null");
        this.claimAmount = Objects.requireNonNull(claimAmount, "Claim amount cannot be null");
        if (claimAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Claim amount must be greater than zero");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Claim description cannot be blank");
        }
        this.description = description.trim();
        this.incidentDate = Objects.requireNonNull(incidentDate, "Incident date cannot be null");
        this.priority = Objects.requireNonNull(priority, "Claim priority cannot be null");
        this.approvedAmount = BigDecimal.ZERO;
        this.status = ClaimStatus.SUBMITTED;
        this.decisionReason = "";
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public String getPolicyId() {
        return policyId;
    }

    public BigDecimal getClaimAmount() {
        return claimAmount;
    }

    public BigDecimal getApprovedAmount() {
        return approvedAmount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public ClaimPriority getPriority() {
        return priority;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public void moveToUnderReview() {
        this.status = ClaimStatus.UNDER_REVIEW;
    }

    public void approve(BigDecimal approvedAmount, String reason) {
        this.approvedAmount = Objects.requireNonNull(approvedAmount, "Approved amount cannot be null");
        this.decisionReason = reason == null ? "Approved by Claims Officer" : reason.trim();
        this.status = approvedAmount.compareTo(claimAmount) == 0
                ? ClaimStatus.APPROVED
                : ClaimStatus.PARTIALLY_APPROVED;
    }

    public void reject(String reason) {
        this.approvedAmount = BigDecimal.ZERO;
        this.decisionReason = reason.trim();
        this.status = ClaimStatus.REJECTED;
    }

    public void markSettled() {
        this.status = ClaimStatus.SETTLED;
    }

    @Override
    public int compareTo(Claim other) {
        int priorityCmp = Integer.compare(this.priority.getRank(), other.priority.getRank());
        if (priorityCmp != 0) {
            return priorityCmp;
        }
        int timeCmp = this.getCreatedAt().compareTo(other.getCreatedAt());
        if (timeCmp != 0) {
            return timeCmp;
        }
        return this.claimNumber.compareTo(other.claimNumber);
    }

    @Override
    public String toString() {
        return String.format("Claim[%s | Policy=%s | Requested=INR %s | Approved=INR %s | Priority=%s | Status=%s]",
                claimNumber, policyId, claimAmount, approvedAmount, priority, status);
    }
}
