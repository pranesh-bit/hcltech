package com.insurance;

import com.insurance.exception.*;
import com.insurance.model.*;
import com.insurance.repository.InMemoryRepository;
import com.insurance.repository.Repository;
import com.insurance.service.ClaimProcessingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClaimProcessingServiceTest {

    private Repository<Policy> policyRepo;
    private Repository<InsuranceClaim> claimRepo;
    private Repository<Settlement> settlementRepo;
    private ClaimProcessingService claimService;

    private ClaimsOfficer officer;
    private Policyholder policyholder;
    private Policy activePolicy;

    @BeforeEach
    void setUp() {
        policyRepo = new InMemoryRepository<>();
        claimRepo = new InMemoryRepository<>();
        settlementRepo = new InMemoryRepository<>();
        claimService = new ClaimProcessingService(policyRepo, claimRepo, settlementRepo);

        officer = new ClaimsOfficer("OFF-1", "Arjun Mehta", "arjun@insurance.com", "9800000002", 400_000.0);
        policyholder = new Policyholder("CUST-1", "Anita Sharma", "anita@example.com", "9876543210", "BCDEF2345G", "Bengaluru");
        HealthInsuranceProduct product = new HealthInsuranceProduct("PRD-HLT-01", "Health Shield Plus", 300_000.0, 12_000.0, false, 1);

        activePolicy = new Policy(
                "POL-HLT-1001",
                policyholder,
                product,
                300_000.0,
                14_160.0,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31)
        );
        policyRepo.save(activePolicy);
    }

    @Test
    void claimExceedingRemainingCoverageThrowsCheckedException() {
        assertThrows(CoverageLimitExceededException.class, () ->
                claimService.submitClaim(activePolicy.getPolicyNumber(), 350_000.0, "Major surgery",
                        LocalDate.of(2026, 3, 15), ClaimPriority.HIGH));
    }

    @Test
    void claimOutsidePolicyDatesThrowsInvalidTransitionException() {
        assertThrows(InvalidClaimStatusTransitionException.class, () ->
                claimService.submitClaim(activePolicy.getPolicyNumber(), 50_000.0, "Out of term incident",
                        LocalDate.of(2027, 1, 5), ClaimPriority.NORMAL));
    }

    @Test
    void priorityQueueOrdersUrgentBeforeNormalAndLow() throws CoverageLimitExceededException {
        InsuranceClaim low = claimService.submitClaim(activePolicy.getPolicyNumber(), 10_000.0, "Checkup",
                LocalDate.of(2026, 2, 1), ClaimPriority.LOW);
        InsuranceClaim urgent = claimService.submitClaim(activePolicy.getPolicyNumber(), 80_000.0, "Emergency ICU",
                LocalDate.of(2026, 2, 2), ClaimPriority.URGENT);
        InsuranceClaim normal = claimService.submitClaim(activePolicy.getPolicyNumber(), 20_000.0, "Lab tests",
                LocalDate.of(2026, 2, 3), ClaimPriority.NORMAL);

        assertEquals(3, claimService.getPendingReviewCount());
        assertEquals(urgent.getClaimNumber(), claimService.peekNextClaim().orElseThrow().getClaimNumber());
        assertEquals(List.of(urgent, normal, low), claimService.getQueuedClaimsSnapshot());
    }

    @Test
    void strictStateMachineAndRbacAndSettlementProtection() throws CoverageLimitExceededException {
        InsuranceClaim claim = claimService.submitClaim(activePolicy.getPolicyNumber(), 120_000.0, "Hospital admission",
                LocalDate.of(2026, 4, 10), ClaimPriority.HIGH);

        ClaimDocument doc = claimService.attachDocument(claim.getClaimNumber(), "bill.pdf", "Invoice", 102_400L);
        assertEquals(1, claim.getDocuments().size());
        assertEquals("bill.pdf", doc.getOriginalFilename());

        // Illegal skip from SUBMITTED -> APPROVED
        assertThrows(InvalidClaimStatusTransitionException.class,
                () -> claimService.approveClaim(officer, claim.getClaimNumber(), 100_000.0, "Skipping steps"));

        // Non-officer cannot adjudicate
        assertThrows(UnauthorizedOfficerActionException.class,
                () -> claimService.verifyAndAssessClaim(policyholder, claim.getClaimNumber(), 110_000.0, 10_000.0, "Self-review"));

        // Valid multi-stage workflow -> PARTIALLY_APPROVED -> SETTLED
        claimService.verifyAndAssessClaim(officer, claim.getClaimNumber(), 110_000.0, 10_000.0, "Deductible applied");
        assertEquals(ClaimStatus.PENDING_DECISION, claim.getStatus());

        claimService.approveClaim(officer, claim.getClaimNumber(), 100_000.0, "Approved minus deductible");
        assertEquals(ClaimStatus.PARTIALLY_APPROVED, claim.getStatus());
        assertEquals(200_000.0, activePolicy.getRemainingCoverage(), 0.01);

        Settlement settlement = claimService.settleClaim("SET-101", officer, claim.getClaimNumber(), 100_000.0);
        assertEquals(ClaimStatus.SETTLED, claim.getStatus());
        assertTrue(settlement.getPaymentReference().startsWith("SET-PAY-"));

        // Duplicate settlement blocked
        assertThrows(DuplicateEntityException.class,
                () -> claimService.settleClaim("SET-102", officer, claim.getClaimNumber(), 100_000.0));
    }

    @Test
    void rejectedClaimRequiresReasonAndCannotBeSettled() throws CoverageLimitExceededException {
        InsuranceClaim claim = claimService.submitClaim(activePolicy.getPolicyNumber(), 25_000.0, "Cosmetic procedure",
                LocalDate.of(2026, 5, 1), ClaimPriority.NORMAL);

        assertThrows(IllegalArgumentException.class,
                () -> claimService.rejectClaim(officer, claim.getClaimNumber(), "   "));

        claimService.rejectClaim(officer, claim.getClaimNumber(), "Excluded under policy terms");
        assertEquals(ClaimStatus.REJECTED, claim.getStatus());

        assertThrows(InvalidClaimStatusTransitionException.class,
                () -> claimService.settleClaim("SET-999", officer, claim.getClaimNumber(), 25_000.0));
    }
}
