package com.insurance.claims;

import com.insurance.claims.exception.CoverageLimitExceededException;
import com.insurance.claims.exception.DuplicateEntityException;
import com.insurance.claims.exception.InvalidClaimStateException;
import com.insurance.claims.exception.PolicyNotFoundException;
import com.insurance.claims.exception.UnauthorizedOfficerActionException;
import com.insurance.claims.model.*;
import com.insurance.claims.repository.InMemoryRepository;
import com.insurance.claims.repository.Repository;
import com.insurance.claims.service.ClaimProcessingService;
import com.insurance.claims.service.PolicyIssuanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Day 12 — A1 Core Java Practical (Insurance Policy & Claims Management System)")
class InsuranceCoreServiceTest {

    private Repository<User, String> userRepo;
    private Repository<InsuranceProduct, String> productRepo;
    private Repository<Quote, String> quoteRepo;
    private Repository<Policy, String> policyRepo;
    private Repository<Claim, String> claimRepo;
    private Repository<Settlement, String> settlementRepo;

    private PolicyIssuanceService policyService;
    private ClaimProcessingService claimService;

    private User customer;
    private User officer;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        userRepo = new InMemoryRepository<>();
        productRepo = new InMemoryRepository<>();
        quoteRepo = new InMemoryRepository<>();
        policyRepo = new InMemoryRepository<>();
        claimRepo = new InMemoryRepository<>();
        settlementRepo = new InMemoryRepository<>();

        policyService = new PolicyIssuanceService(userRepo, productRepo, quoteRepo, policyRepo);
        claimService = new ClaimProcessingService(policyRepo, claimRepo, settlementRepo);

        today = LocalDate.now();
        customer = new User("CUST-101", "Pranesh Raj", "pranesh.raj@insurance.com", "9845012345", UserRole.POLICYHOLDER);
        officer = new User("OFF-301", "Priya Nair", "priya.officer@insurance.com", "9822233344", UserRole.CLAIMS_OFFICER);
        userRepo.save(customer);
        userRepo.save(officer);

        productRepo.saveAll(List.of(
                new HealthInsuranceProduct(
                        "PRD-HLT-01", "Health Shield Plus", "Hospitalization cover",
                        new BigDecimal("500000.00"), new BigDecimal("10000.00"),
                        Set.of("Cashless", "Daycare"), true, true, 4500),
                new MotorInsuranceProduct(
                        "PRD-MOT-01", "Auto Protect", "Comprehensive car insurance",
                        new BigDecimal("400000.00"), new BigDecimal("10000.00"),
                        Set.of("ZeroDep", "RSA"), true, "FOUR_WHEELER", true),
                new LifeInsuranceProduct(
                        "PRD-LIF-01", "Term Life Secure", "Term cover with rider",
                        new BigDecimal("5000000.00"), new BigDecimal("10000.00"),
                        Set.of("TermCover"), true, 20, true)
        ));
    }

    private Policy issueSampleHealthPolicy(String quoteId, String policyId, LocalDate startDate) {
        policyService.generateQuote(quoteId, customer.getId(), "PRD-HLT-01");
        policyService.acceptQuote(quoteId);
        return policyService.issuePolicyFromQuote(policyId, quoteId, startDate, 1);
    }

    @Test
    @DisplayName("Flow 1: Generate quote, accept it, and issue active policy")
    void testQuoteAcceptanceAndPolicyIssuance() {
        Quote quote = policyService.generateQuote("QUO-1", customer.getId(), "PRD-HLT-01");
        assertEquals(QuoteStatus.GENERATED, quote.getStatus());
        assertEquals(new BigDecimal("11000.00"), quote.getQuotedPremium()); // 10000 * 1.10

        policyService.acceptQuote("QUO-1");
        Policy policy = policyService.issuePolicyFromQuote("POL-1", "QUO-1", today, 1);

        assertEquals(PolicyStatus.ACTIVE, policy.getStatus());
        assertTrue(policy.getPolicyNumber().startsWith("POL-HLT-"));
        assertEquals(new BigDecimal("500000.00"), policy.getSumInsured());
    }

    @Test
    @DisplayName("Flow 1: Issuing policy from unaccepted quote throws InvalidClaimStateException")
    void testCannotIssuePolicyFromUnacceptedQuote() {
        policyService.generateQuote("QUO-1", customer.getId(), "PRD-HLT-01");
        assertThrows(InvalidClaimStateException.class, () ->
                policyService.issuePolicyFromQuote("POL-1", "QUO-1", today, 1));
    }

    @Test
    @DisplayName("Flow 1: Preventing duplicate policy issuance from the same accepted quote")
    void testPreventDuplicatePolicyPerQuote() {
        issueSampleHealthPolicy("QUO-1", "POL-1", today);
        assertThrows(DuplicateEntityException.class, () ->
                policyService.issuePolicyFromQuote("POL-2", "QUO-1", today, 1));
    }

    @Test
    @DisplayName("Flow 1: TreeMap returns customer policies sorted chronologically by start date")
    void testTreeMapCustomerPoliciesTimeline() {
        issueSampleHealthPolicy("QUO-2", "POL-LATE", today.plusDays(10));
        issueSampleHealthPolicy("QUO-1", "POL-EARLY", today.minusDays(5));

        TreeMap<LocalDate, List<Policy>> timeline = policyService.getCustomerPoliciesTimeline(customer.getId());
        assertEquals(2, timeline.size());
        assertEquals("POL-EARLY", timeline.firstEntry().getValue().get(0).getId());
        assertEquals("POL-LATE", timeline.lastEntry().getValue().get(0).getId());
    }

    @Test
    @DisplayName("Flow 2: Claim submission fails when policy does not exist")
    void testClaimAgainstUnknownPolicyThrows() {
        assertThrows(PolicyNotFoundException.class, () ->
                claimService.submitClaim("CLM-1", "POL-MISSING", new BigDecimal("10000.00"),
                        "Medical bill", today, ClaimPriority.NORMAL));
    }

    @Test
    @DisplayName("Flow 2: Claim rejected if incident date is outside policy coverage window")
    void testClaimIncidentOutsidePolicyPeriodThrows() {
        issueSampleHealthPolicy("QUO-1", "POL-1", today);
        assertThrows(InvalidClaimStateException.class, () ->
                claimService.submitClaim("CLM-1", "POL-1", new BigDecimal("10000.00"),
                        "Old hospital bill", today.minusDays(1), ClaimPriority.NORMAL));
    }

    @Test
    @DisplayName("Flow 2: Checked CoverageLimitExceededException thrown when claim exceeds available coverage")
    void testCheckedCoverageLimitExceededException() {
        issueSampleHealthPolicy("QUO-1", "POL-1", today.minusDays(5));
        CoverageLimitExceededException ex = assertThrows(CoverageLimitExceededException.class, () ->
                claimService.submitClaim("CLM-1", "POL-1", new BigDecimal("600000.00"),
                        "Surgery exceeding 500k sum insured", today, ClaimPriority.HIGH));

        assertEquals(new BigDecimal("600000.00"), ex.getRequestedAmount());
        assertEquals(new BigDecimal("500000.00"), ex.getAvailableCoverage());
    }

    @Test
    @DisplayName("Flow 2: PriorityQueue delivers URGENT claims ahead of NORMAL and LOW claims")
    void testClaimPriorityQueueOrdering() throws CoverageLimitExceededException {
        issueSampleHealthPolicy("QUO-1", "POL-1", today.minusDays(10));
        claimService.submitClaim("CLM-LOW", "POL-1", new BigDecimal("15000.00"),
                "Pharmacy bill", today, ClaimPriority.LOW);
        claimService.submitClaim("CLM-URGENT", "POL-1", new BigDecimal("80000.00"),
                "Emergency ICU admission", today, ClaimPriority.URGENT);

        assertEquals(2, claimService.getPendingReviewCount());
        assertEquals("CLM-URGENT", claimService.peekNextClaim().orElseThrow().getId());
    }

    @Test
    @DisplayName("Flow 2: Unauthorized policyholder cannot approve claims (RBAC)")
    void testUnauthorizedApprovalThrows() throws CoverageLimitExceededException {
        issueSampleHealthPolicy("QUO-1", "POL-1", today.minusDays(5));
        claimService.submitClaim("CLM-1", "POL-1", new BigDecimal("50000.00"),
                "Clinic procedure", today, ClaimPriority.NORMAL);

        assertThrows(UnauthorizedOfficerActionException.class, () ->
                claimService.reviewAndApproveNext(customer, new BigDecimal("50000.00"), "Self approve"));
    }

    @Test
    @DisplayName("Flow 2: Partial approval + settlement updates claim to SETTLED and reduces available coverage")
    void testPartialApprovalSettlementAndCoverageDeduction() throws CoverageLimitExceededException {
        issueSampleHealthPolicy("QUO-1", "POL-1", today.minusDays(5));
        claimService.submitClaim("CLM-1", "POL-1", new BigDecimal("200000.00"),
                "Hospitalization", today, ClaimPriority.HIGH);

        Claim partial = claimService.reviewAndApproveNext(
                officer, new BigDecimal("150000.00"), "Non-medical consumables excluded");
        assertEquals(ClaimStatus.PARTIALLY_APPROVED, partial.getStatus());

        Settlement settlement = claimService.settleClaim("SET-1", officer, "CLM-1", new BigDecimal("150000.00"));
        assertEquals(SettlementStatus.SUCCESS, settlement.getStatus());
        assertTrue(settlement.getPaymentReference().startsWith("SET-PAY-"));
        assertEquals(ClaimStatus.SETTLED, partial.getStatus());
        assertEquals(new BigDecimal("350000.00"), claimService.getAvailableCoverage("POL-1"));
    }

    @Test
    @DisplayName("Flow 2: Duplicate settlement and settling rejected claims are prevented")
    void testDuplicateAndRejectedClaimSettlementGuards() throws CoverageLimitExceededException {
        issueSampleHealthPolicy("QUO-1", "POL-1", today.minusDays(5));
        claimService.submitClaim("CLM-1", "POL-1", new BigDecimal("50000.00"),
                "Valid claim", today, ClaimPriority.URGENT);
        claimService.submitClaim("CLM-2", "POL-1", new BigDecimal("40000.00"),
                "Excluded cosmetic surgery", today, ClaimPriority.LOW);

        claimService.reviewAndApproveNext(officer, new BigDecimal("50000.00"), "Approved");
        claimService.settleClaim("SET-1", officer, "CLM-1", new BigDecimal("50000.00"));
        assertThrows(DuplicateEntityException.class, () ->
                claimService.settleClaim("SET-2", officer, "CLM-1", new BigDecimal("50000.00")));

        Claim rejected = claimService.reviewAndRejectNext(officer, "Cosmetic procedure excluded");
        assertEquals(ClaimStatus.REJECTED, rejected.getStatus());
        assertThrows(InvalidClaimStateException.class, () ->
                claimService.settleClaim("SET-3", officer, "CLM-2", new BigDecimal("10000.00")));
    }

    @Test
    @DisplayName("Flow 2: Rejection requires a non-blank decision reason")
    void testRejectionRequiresReason() throws CoverageLimitExceededException {
        issueSampleHealthPolicy("QUO-1", "POL-1", today.minusDays(5));
        claimService.submitClaim("CLM-1", "POL-1", new BigDecimal("25000.00"),
                "Minor claim", today, ClaimPriority.NORMAL);

        assertThrows(InvalidClaimStateException.class, () ->
                claimService.reviewAndRejectNext(officer, "   "));
    }

    @Test
    @DisplayName("Polymorphism: Health (+10% rider), Motor (+15% zero-dep), and Life (+1500 flat) calculate dynamically")
    void testPolymorphicPremiumCalculation() {
        InsuranceProduct health = productRepo.findById("PRD-HLT-01").orElseThrow();
        InsuranceProduct motor = productRepo.findById("PRD-MOT-01").orElseThrow();
        InsuranceProduct life = productRepo.findById("PRD-LIF-01").orElseThrow();

        assertEquals(new BigDecimal("11000.00"), health.calculateAnnualPremium());
        assertEquals(new BigDecimal("11500.00"), motor.calculateAnnualPremium());
        assertEquals(new BigDecimal("11500.00"), life.calculateAnnualPremium());
        assertTrue(health.requiresUnderwritingReview());
        assertTrue(life.requiresUnderwritingReview());
    }

    @Test
    @DisplayName("Generics: Repository saveAll and findMatching work with bounded PECS wildcards")
    void testGenericRepositoryBoundedWildcards() {
        List<HealthInsuranceProduct> healthProducts = List.of(
                new HealthInsuranceProduct("H-1", "Care Basic", "Basic", new BigDecimal("200000"),
                        new BigDecimal("5000"), Set.of("OPD"), true, false, 1000),
                new HealthInsuranceProduct("H-2", "Care Max", "Max", new BigDecimal("1000000"),
                        new BigDecimal("15000"), Set.of("IPD"), true, true, 5000)
        );
        productRepo.saveAll(healthProducts); // Collection<? extends InsuranceProduct>

        List<InsuranceProduct> healthFound = productRepo.findMatching(
                p -> p.getProductType() == ProductType.HEALTH);
        assertEquals(3, healthFound.size());
    }
}
