package com.insurance.claims.service;

import com.insurance.claims.exception.CoverageLimitExceededException;
import com.insurance.claims.exception.DuplicateEntityException;
import com.insurance.claims.exception.InvalidClaimStateException;
import com.insurance.claims.exception.PolicyNotFoundException;
import com.insurance.claims.exception.UnauthorizedOfficerActionException;
import com.insurance.claims.model.*;
import com.insurance.claims.repository.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Core Flow 2 Service: Claim submission with incident-date & available-coverage validation,
 * priority-ordered Claims Officer review queue ({@link PriorityQueue}), RBAC checks,
 * approval/rejection decisions, and duplicate-free claim settlements.
 */
public class ClaimProcessingService {

    private final Repository<Policy, String> policyRepository;
    private final Repository<Claim, String> claimRepository;
    private final Repository<Settlement, String> settlementRepository;

    private final PriorityQueue<Claim> reviewQueue = new PriorityQueue<>();
    private final Set<String> issuedClaimNumbers = new HashSet<>();
    private final Set<String> settledClaimIds = new HashSet<>();
    private int claimSequence = 5000;
    private int paymentRefSequence = 9000;

    public ClaimProcessingService(
            Repository<Policy, String> policyRepository,
            Repository<Claim, String> claimRepository,
            Repository<Settlement, String> settlementRepository
    ) {
        this.policyRepository = Objects.requireNonNull(policyRepository, "Policy repository is required");
        this.claimRepository = Objects.requireNonNull(claimRepository, "Claim repository is required");
        this.settlementRepository = Objects.requireNonNull(settlementRepository, "Settlement repository is required");
    }

    /**
     * Simplified MVP coverage rule from Module 5:
     * {@code availableCoverage = policy.sumInsured - previouslySettledEligibleAmounts}.
     */
    public BigDecimal getAvailableCoverage(String policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyId));

        List<Claim> policyClaims = claimRepository.findMatching(c -> c.getPolicyId().equals(policyId));
        BigDecimal settledTotal = BigDecimal.ZERO;
        for (Claim claim : policyClaims) {
            if (claim.getStatus() == ClaimStatus.SETTLED) {
                settledTotal = settledTotal.add(claim.getApprovedAmount());
            }
        }
        BigDecimal remaining = policy.getSumInsured().subtract(settledTotal);
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }

    /**
     * Submits a new claim after validating policy existence, active coverage on incident date,
     * and remaining available coverage. Enqueues the claim in the officer PriorityQueue.
     */
    public Claim submitClaim(
            String claimId,
            String policyId,
            BigDecimal claimAmount,
            String description,
            LocalDate incidentDate,
            ClaimPriority priority
    ) throws CoverageLimitExceededException {
        Objects.requireNonNull(claimAmount, "Claim amount cannot be null");
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyId));

        if (!policy.isActiveOn(incidentDate)) {
            throw new InvalidClaimStateException(String.format(
                    "Policy %s was not ACTIVE on incident date %s (valid %s..%s, status=%s)",
                    policy.getPolicyNumber(), incidentDate, policy.getStartDate(),
                    policy.getEndDate(), policy.getStatus()));
        }

        BigDecimal availableCoverage = getAvailableCoverage(policyId);
        if (claimAmount.compareTo(availableCoverage) > 0) {
            throw new CoverageLimitExceededException(
                    String.format("Requested claim INR %s exceeds available coverage INR %s for policy %s",
                            claimAmount, availableCoverage, policy.getPolicyNumber()),
                    policy.getPolicyNumber(),
                    claimAmount,
                    availableCoverage
            );
        }

        String claimNumber = generateUniqueClaimNumber();
        Claim claim = new Claim(claimId, claimNumber, policyId, claimAmount, description, incidentDate, priority);
        claimRepository.save(claim);
        reviewQueue.offer(claim);
        return claim;
    }

    public int getPendingReviewCount() {
        return reviewQueue.size();
    }

    public Optional<Claim> peekNextClaim() {
        return Optional.ofNullable(reviewQueue.peek());
    }

    /**
     * Returns a sorted snapshot of queued claims without mutating the underlying PriorityQueue.
     */
    public List<Claim> getQueuedClaimsSnapshot() {
        PriorityQueue<Claim> copy = new PriorityQueue<>(reviewQueue);
        List<Claim> ordered = new ArrayList<>();
        while (!copy.isEmpty()) {
            ordered.add(copy.poll());
        }
        return Collections.unmodifiableList(ordered);
    }

    /**
     * Claims Officer (or Admin) reviews and approves (fully or partially) the highest-priority pending claim.
     */
    public Claim reviewAndApproveNext(User reviewer, BigDecimal approvedAmount, String reason)
            throws CoverageLimitExceededException {
        enforceClaimsOfficerOrAdmin(reviewer);
        Objects.requireNonNull(approvedAmount, "Approved amount cannot be null");

        Claim claim = reviewQueue.peek();
        if (claim == null) {
            throw new InvalidClaimStateException("No pending claims in review queue");
        }

        claim.moveToUnderReview();

        if (approvedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidClaimStateException("Approved amount must be greater than zero");
        }
        if (approvedAmount.compareTo(claim.getClaimAmount()) > 0) {
            throw new InvalidClaimStateException(String.format(
                    "Approved amount INR %s cannot exceed requested claim amount INR %s",
                    approvedAmount, claim.getClaimAmount()));
        }

        BigDecimal availableCoverage = getAvailableCoverage(claim.getPolicyId());
        if (approvedAmount.compareTo(availableCoverage) > 0) {
            Policy policy = policyRepository.findById(claim.getPolicyId()).orElseThrow();
            throw new CoverageLimitExceededException(
                    String.format("Approved amount INR %s exceeds available coverage INR %s for policy %s",
                            approvedAmount, availableCoverage, policy.getPolicyNumber()),
                    policy.getPolicyNumber(),
                    approvedAmount,
                    availableCoverage
            );
        }

        reviewQueue.poll();
        claim.approve(approvedAmount, reason);
        return claim;
    }

    /**
     * Claims Officer (or Admin) rejects the highest-priority pending claim with a mandatory reason.
     */
    public Claim reviewAndRejectNext(User reviewer, String reason) {
        enforceClaimsOfficerOrAdmin(reviewer);
        if (reason == null || reason.trim().isEmpty()) {
            throw new InvalidClaimStateException("A rejection reason is mandatory when rejecting a claim");
        }

        Claim claim = reviewQueue.poll();
        if (claim == null) {
            throw new InvalidClaimStateException("No pending claims in review queue");
        }
        claim.moveToUnderReview();
        claim.reject(reason);
        return claim;
    }

    /**
     * Settles an APPROVED or PARTIALLY_APPROVED claim, recording a unique payment reference
     * and transitioning the claim status to SETTLED.
     */
    public Settlement settleClaim(String settlementId, User reviewer, String claimId, BigDecimal amountPaid) {
        enforceClaimsOfficerOrAdmin(reviewer);
        Objects.requireNonNull(amountPaid, "Settlement amount cannot be null");

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new PolicyNotFoundException("Claim not found: " + claimId));

        if (settledClaimIds.contains(claimId) || claim.getStatus() == ClaimStatus.SETTLED) {
            throw new DuplicateEntityException("Claim is already settled: " + claim.getClaimNumber());
        }
        if (claim.getStatus() != ClaimStatus.APPROVED && claim.getStatus() != ClaimStatus.PARTIALLY_APPROVED) {
            throw new InvalidClaimStateException(
                    "Only APPROVED or PARTIALLY_APPROVED claims can be settled; current status: " + claim.getStatus());
        }
        if (amountPaid.compareTo(BigDecimal.ZERO) <= 0 || amountPaid.compareTo(claim.getApprovedAmount()) > 0) {
            throw new InvalidClaimStateException(String.format(
                    "Settlement amount INR %s must be > 0 and <= approved amount INR %s",
                    amountPaid, claim.getApprovedAmount()));
        }

        String paymentReference = "SET-PAY-" + (++paymentRefSequence);
        Settlement settlement = new Settlement(
                settlementId, claimId, amountPaid, paymentReference, SettlementStatus.SUCCESS);
        settledClaimIds.add(claimId);
        claim.markSettled();
        return settlementRepository.save(settlement);
    }

    private void enforceClaimsOfficerOrAdmin(User user) {
        Objects.requireNonNull(user, "Reviewer user cannot be null");
        if (user.getRole() != UserRole.CLAIMS_OFFICER && user.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedOfficerActionException(String.format(
                    "User %s with role %s is not authorized to adjudicate or settle claims",
                    user.getFullName(), user.getRole()));
        }
    }

    private String generateUniqueClaimNumber() {
        String candidate;
        do {
            claimSequence++;
            candidate = "CLM-" + claimSequence;
        } while (!issuedClaimNumbers.add(candidate));
        return candidate;
    }
}
