package com.insurance.model;

import com.insurance.exception.InvalidClaimStatusTransitionException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Insurance claim submitted against an active policy.
 * Enforces {@link ClaimStatus#canTransitionTo(ClaimStatus)} state transitions and
 * implements {@link Comparable} for PriorityQueue review ordering.
 */
public class InsuranceClaim extends BaseEntity implements Comparable<InsuranceClaim> {

    private final String claimNumber;
    private final String policyNumber;
    private final String category;
    private final double claimAmount;
    private final String description;
    private final LocalDate incidentDate;
    private final ClaimPriority priority;

    private double approvedAmount;
    private ClaimStatus status;
    private String decisionReason;
    private ClaimAssessment assessment;
    private final List<ClaimDocument> documents = new ArrayList<>();

    public InsuranceClaim(
            String claimId,
            String claimNumber,
            String policyNumber,
            String category,
            double claimAmount,
            String description,
            LocalDate incidentDate,
            ClaimPriority priority
    ) {
        super(Objects.requireNonNull(claimId, "Claim ID cannot be null").trim());
        if (claimNumber == null || claimNumber.isBlank()) {
            throw new IllegalArgumentException("Claim number cannot be blank");
        }
        if (claimAmount <= 0) {
            throw new IllegalArgumentException("Claim amount must be greater than zero");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Claim description cannot be blank");
        }
        this.claimNumber = claimNumber.trim();
        this.policyNumber = Objects.requireNonNull(policyNumber, "Policy number cannot be null").trim();
        this.category = Objects.requireNonNull(category, "Category cannot be null").trim().toUpperCase();
        this.claimAmount = claimAmount;
        this.description = description.trim();
        this.incidentDate = Objects.requireNonNull(incidentDate, "Incident date cannot be null");
        this.priority = Objects.requireNonNull(priority, "Claim priority cannot be null");
        this.approvedAmount = 0.0;
        this.status = ClaimStatus.SUBMITTED;
        this.decisionReason = "";
    }

    public String getClaimNumber() { return claimNumber; }
    public String getPolicyNumber() { return policyNumber; }
    public String getCategory() { return category; }
    public double getClaimAmount() { return claimAmount; }
    public double getApprovedAmount() { return approvedAmount; }
    public String getDescription() { return description; }
    public LocalDate getIncidentDate() { return incidentDate; }
    public ClaimPriority getPriority() { return priority; }
    public ClaimStatus getStatus() { return status; }
    public String getDecisionReason() { return decisionReason; }
    public ClaimAssessment getAssessment() { return assessment; }

    public List<ClaimDocument> getDocuments() {
        return Collections.unmodifiableList(documents);
    }

    public void attachDocument(ClaimDocument document) {
        Objects.requireNonNull(document, "Document cannot be null");
        documents.add(document);
    }

    public void transitionTo(ClaimStatus target) {
        Objects.requireNonNull(target, "Target status cannot be null");
        if (!this.status.canTransitionTo(target)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Illegal claim transition from %s to %s for %s",
                            this.status, target, this.claimNumber),
                    this.status,
                    target
            );
        }
        this.status = target;
    }

    public void recordAssessment(ClaimAssessment assessment) {
        Objects.requireNonNull(assessment, "Claim assessment cannot be null");
        this.assessment = assessment;
    }

    public void approve(double approvedAmount, String reason) {
        if (approvedAmount <= 0 || approvedAmount > claimAmount) {
            throw new IllegalArgumentException("Approved amount must be > 0 and <= claimed amount");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Approval decision reason is mandatory");
        }
        ClaimStatus target = Double.compare(approvedAmount, claimAmount) == 0
                ? ClaimStatus.APPROVED
                : ClaimStatus.PARTIALLY_APPROVED;
        transitionTo(target);
        this.approvedAmount = approvedAmount;
        this.decisionReason = reason.trim();
    }

    public void reject(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason is mandatory");
        }
        transitionTo(ClaimStatus.REJECTED);
        this.approvedAmount = 0.0;
        this.decisionReason = reason.trim();
    }

    public void markSettled() {
        transitionTo(ClaimStatus.SETTLED);
    }

    @Override
    public int compareTo(InsuranceClaim other) {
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
        return String.format("Claim[%s | Policy=%s | Requested=INR %.2f | Approved=INR %.2f | Priority=%s | Status=%s]",
                claimNumber, policyNumber, claimAmount, approvedAmount, priority, status);
    }
}
