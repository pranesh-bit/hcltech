package com.insurance.service;

import com.insurance.constants.InsuranceConstants;
import com.insurance.exception.*;
import com.insurance.model.*;
import com.insurance.repository.Repository;

import java.time.LocalDate;
import java.util.*;

/**
 * Core Flow 2 Service (FR5-FR8):
 * - Claim submission validating active policy, incident date, minimum amount & remaining coverage (NFR-3)
 * - Supporting document attachment with 5 MB limit enforcement
 * - Claims Officer PriorityQueue review queue & strict 9-state ClaimStatus workflow (NFR-2)
 * - RBAC adjudication checks & duplicate-free claim settlements (NFR-1)
 */
public class ClaimProcessingService {

    private final Repository<Policy> policyRepository;
    private final Repository<InsuranceClaim> claimRepository;
    private final Repository<Settlement> settlementRepository;

    private final PriorityQueue<InsuranceClaim> reviewQueue = new PriorityQueue<>();
    private final Set<String> issuedClaimNumbers = new HashSet<>();
    private final Set<String> settledClaimNumbers = new HashSet<>();
    private int claimSequence = 1000;
    private int assessmentSequence = 0;
    private int documentSequence = 0;
    private int paymentRefSequence = 9000;

    public ClaimProcessingService(
            Repository<Policy> policyRepository,
            Repository<InsuranceClaim> claimRepository,
            Repository<Settlement> settlementRepository
    ) {
        this.policyRepository = Objects.requireNonNull(policyRepository, "Policy repository is required");
        this.claimRepository = Objects.requireNonNull(claimRepository, "Claim repository is required");
        this.settlementRepository = Objects.requireNonNull(settlementRepository, "Settlement repository is required");
    }

    /**
     * FR5: Submits a new claim against an active policy and places it in the officer PriorityQueue.
     */
    public InsuranceClaim submitClaim(
            String policyNumber,
            double claimAmount,
            String description,
            LocalDate incidentDate,
            ClaimPriority priority
    ) throws CoverageLimitExceededException {
        Policy policy = policyRepository.findById(policyNumber)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyNumber));

        if (claimAmount < InsuranceConstants.MINIMUM_CLAIM_AMOUNT) {
            throw new IllegalArgumentException(String.format(
                    "Claim amount INR %.2f is below minimum threshold INR %.2f",
                    claimAmount, InsuranceConstants.MINIMUM_CLAIM_AMOUNT));
        }

        if (!policy.isActiveOn(incidentDate)) {
            throw new InvalidClaimStatusTransitionException(String.format(
                    "Policy %s was not ACTIVE on incident date %s (valid %s..%s, status=%s)",
                    policy.getPolicyNumber(), incidentDate, policy.getStartDate(),
                    policy.getEndDate(), policy.getStatus()));
        }

        double availableCoverage = policy.getRemainingCoverage();
        if (claimAmount > availableCoverage) {
            throw new CoverageLimitExceededException(
                    String.format("Requested claim INR %.2f exceeds remaining coverage INR %.2f for policy %s",
                            claimAmount, availableCoverage, policy.getPolicyNumber()),
                    policy.getPolicyNumber(),
                    claimAmount,
                    availableCoverage
            );
        }

        String claimNumber = generateUniqueClaimNumber();
        InsuranceClaim claim = new InsuranceClaim(
                claimNumber,
                claimNumber,
                policy.getPolicyNumber(),
                policy.getProductCategorySnapshot(),
                claimAmount,
                description,
                incidentDate,
                priority
        );
        claimRepository.save(claim);
        reviewQueue.offer(claim);
        return claim;
    }

    /**
     * Attaches a supporting document to an existing claim while enforcing the 5 MB file limit.
     */
    public ClaimDocument attachDocument(
            String claimNumber,
            String originalFilename,
            String documentType,
            long fileSizeBytes
    ) {
        InsuranceClaim claim = getClaimOrThrow(claimNumber);
        if (fileSizeBytes <= 0 || fileSizeBytes > InsuranceConstants.MAX_DOCUMENT_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException(String.format(
                    "Document size %d bytes must be > 0 and <= %d bytes",
                    fileSizeBytes, InsuranceConstants.MAX_DOCUMENT_FILE_SIZE_BYTES));
        }
        String docId = "DOC-" + (++documentSequence);
        ClaimDocument document = new ClaimDocument(docId, claim.getClaimNumber(), originalFilename, documentType, fileSizeBytes);
        claim.attachDocument(document);
        return document;
    }

    public int getPendingReviewCount() {
        return reviewQueue.size();
    }

    public Optional<InsuranceClaim> peekNextClaim() {
        return Optional.ofNullable(reviewQueue.peek());
    }

    public List<InsuranceClaim> getQueuedClaimsSnapshot() {
        PriorityQueue<InsuranceClaim> copy = new PriorityQueue<>(reviewQueue);
        List<InsuranceClaim> ordered = new ArrayList<>();
        while (!copy.isEmpty()) {
            ordered.add(copy.poll());
        }
        return Collections.unmodifiableList(ordered);
    }

    /**
     * FR6: Transitions a submitted claim through verification -> assessment -> pending decision.
     */
    public InsuranceClaim verifyAndAssessClaim(
            User reviewer,
            String claimNumber,
            double assessedAmount,
            double deductibleAmount,
            String assessmentNotes
    ) {
        enforceClaimsOfficerOrAdmin(reviewer);
        InsuranceClaim claim = getClaimOrThrow(claimNumber);

        if (claim.getStatus() == ClaimStatus.SUBMITTED) {
            claim.transitionTo(ClaimStatus.UNDER_VERIFICATION);
        }
        if (claim.getStatus() == ClaimStatus.MORE_INFO_REQUIRED) {
            claim.transitionTo(ClaimStatus.UNDER_VERIFICATION);
        }
        claim.transitionTo(ClaimStatus.UNDER_ASSESSMENT);

        String assessmentId = "ASM-" + (++assessmentSequence);
        ClaimAssessment assessment = new ClaimAssessment(
                assessmentId, claim.getClaimNumber(), assessedAmount, deductibleAmount, assessmentNotes);
        claim.recordAssessment(assessment);
        claim.transitionTo(ClaimStatus.PENDING_DECISION);
        return claim;
    }

    /**
     * FR6: Allows a Claims Officer to request additional documents during verification.
     */
    public InsuranceClaim requestMoreInfo(User reviewer, String claimNumber) {
        enforceClaimsOfficerOrAdmin(reviewer);
        InsuranceClaim claim = getClaimOrThrow(claimNumber);
        if (claim.getStatus() == ClaimStatus.SUBMITTED) {
            claim.transitionTo(ClaimStatus.UNDER_VERIFICATION);
        }
        claim.transitionTo(ClaimStatus.MORE_INFO_REQUIRED);
        return claim;
    }

    /**
     * FR6 & FR7: Approves (full or partial) a claim at PENDING_DECISION, enforcing officer approval limit
     * and atomically deducting from the policy's remaining coverage.
     */
    public InsuranceClaim approveClaim(
            User reviewer,
            String claimNumber,
            double approvedAmount,
            String reason
    ) throws CoverageLimitExceededException {
        enforceClaimsOfficerOrAdmin(reviewer);
        InsuranceClaim claim = getClaimOrThrow(claimNumber);

        if (reviewer instanceof ClaimsOfficer officer && approvedAmount > officer.getApprovalLimit()) {
            throw new UnauthorizedOfficerActionException(String.format(
                    "Approved amount INR %.2f exceeds officer %s approval limit INR %.2f",
                    approvedAmount, officer.getName(), officer.getApprovalLimit()));
        }

        Policy policy = policyRepository.findById(claim.getPolicyNumber())
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + claim.getPolicyNumber()));

        if (approvedAmount > policy.getRemainingCoverage()) {
            throw new CoverageLimitExceededException(
                    String.format("Approved amount INR %.2f exceeds remaining coverage INR %.2f for policy %s",
                            approvedAmount, policy.getRemainingCoverage(), policy.getPolicyNumber()),
                    policy.getPolicyNumber(),
                    approvedAmount,
                    policy.getRemainingCoverage()
            );
        }

        if (approvedAmount <= 0 || approvedAmount > claim.getClaimAmount()) {
            throw new IllegalArgumentException(String.format(
                    "Approved amount INR %.2f must be > 0 and <= claimed amount INR %.2f",
                    approvedAmount, claim.getClaimAmount()));
        }

        claim.approve(approvedAmount, reason);
        policy.deductCoverage(approvedAmount);
        reviewQueue.remove(claim);
        return claim;
    }

    /**
     * Convenience flow matching priority-queue batch processing: pops the highest-priority claim,
     * verifies/assesses it, and approves it atomically.
     */
    public InsuranceClaim reviewAndApproveNext(
            User reviewer,
            double approvedAmount,
            double deductibleAmount,
            String reason
    ) throws CoverageLimitExceededException {
        enforceClaimsOfficerOrAdmin(reviewer);
        InsuranceClaim next = reviewQueue.peek();
        if (next == null) {
            throw new InvalidClaimStatusTransitionException("No pending claims in review queue");
        }
        verifyAndAssessClaim(reviewer, next.getClaimNumber(), approvedAmount + deductibleAmount, deductibleAmount, reason);
        return approveClaim(reviewer, next.getClaimNumber(), approvedAmount, reason);
    }

    /**
     * FR6: Rejects a claim with a mandatory decision reason.
     */
    public InsuranceClaim rejectClaim(User reviewer, String claimNumber, String reason) {
        enforceClaimsOfficerOrAdmin(reviewer);
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection reason is mandatory");
        }
        InsuranceClaim claim = getClaimOrThrow(claimNumber);
        if (claim.getStatus() == ClaimStatus.SUBMITTED) {
            claim.transitionTo(ClaimStatus.UNDER_VERIFICATION);
        }
        if (claim.getStatus() == ClaimStatus.UNDER_VERIFICATION) {
            claim.transitionTo(ClaimStatus.UNDER_ASSESSMENT);
        }
        if (claim.getStatus() == ClaimStatus.UNDER_ASSESSMENT) {
            claim.transitionTo(ClaimStatus.PENDING_DECISION);
        }
        claim.reject(reason);
        reviewQueue.remove(claim);
        return claim;
    }

    /**
     * FR8: Settles an APPROVED or PARTIALLY_APPROVED claim once and generates a unique payment reference.
     */
    public Settlement settleClaim(
            String settlementId,
            User reviewer,
            String claimNumber,
            double amountPaid
    ) {
        enforceClaimsOfficerOrAdmin(reviewer);
        InsuranceClaim claim = getClaimOrThrow(claimNumber);

        if (settledClaimNumbers.contains(claimNumber) || claim.getStatus() == ClaimStatus.SETTLED) {
            throw new DuplicateEntityException("Claim is already settled: " + claimNumber);
        }
        if (claim.getStatus() != ClaimStatus.APPROVED && claim.getStatus() != ClaimStatus.PARTIALLY_APPROVED) {
            throw new InvalidClaimStatusTransitionException(
                    "Only APPROVED or PARTIALLY_APPROVED claims can be settled; current status: " + claim.getStatus(),
                    claim.getStatus(),
                    ClaimStatus.SETTLED
            );
        }
        if (amountPaid <= 0 || amountPaid > claim.getApprovedAmount()) {
            throw new IllegalArgumentException(String.format(
                    "Settlement amount INR %.2f must be > 0 and <= approved amount INR %.2f",
                    amountPaid, claim.getApprovedAmount()));
        }

        String paymentReference = InsuranceConstants.SETTLEMENT_PREFIX + "-PAY-" + (++paymentRefSequence);
        Settlement settlement = new Settlement(
                settlementId, claimNumber, amountPaid, paymentReference, SettlementStatus.SUCCESS);
        settledClaimNumbers.add(claimNumber);
        claim.markSettled();
        return settlementRepository.save(settlement);
    }

    /**
     * FR7: Null-safe lookup returning Optional claim details.
     */
    public Optional<InsuranceClaim> findClaimByNumber(String claimNumber) {
        return claimRepository.findById(claimNumber);
    }

    public InsuranceClaim getClaimOrThrow(String claimNumber) {
        return claimRepository.findById(claimNumber)
                .orElseThrow(() -> new ClaimNotFoundException("Claim not found: " + claimNumber));
    }

    private void enforceClaimsOfficerOrAdmin(User user) {
        Objects.requireNonNull(user, "Reviewer user cannot be null");
        UserRole role = user.getUserRole();
        if (role != UserRole.CLAIMS_OFFICER && role != UserRole.ADMIN) {
            throw new UnauthorizedOfficerActionException(String.format(
                    "User %s with role %s is not authorized to adjudicate or settle claims",
                    user.getName(), role));
        }
    }

    private String generateUniqueClaimNumber() {
        String candidate;
        do {
            claimSequence++;
            candidate = InsuranceConstants.CLAIM_PREFIX + "-" + claimSequence;
        } while (!issuedClaimNumbers.add(candidate) || claimRepository.existsById(candidate));
        return candidate;
    }
}
