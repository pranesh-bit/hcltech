package com.insurance;

import com.insurance.exception.CoverageLimitExceededException;
import com.insurance.exception.PolicyNotFoundException;
import com.insurance.model.*;
import com.insurance.repository.InMemoryRepository;
import com.insurance.repository.Repository;
import com.insurance.service.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FilterAnalyticsAndModernJavaTest {

    @Test
    void productCatalogFilterServiceComposesPredicatesAndFunctions() {
        ProductCatalogFilterService filterService = new ProductCatalogFilterService();
        List<InsuranceProduct> catalog = ProductCatalogFilterService.DEFAULT_CATALOG_SUPPLIER.get();
        assertEquals(6, catalog.size());

        List<InsuranceProduct> filtered = filterService.filter(
                catalog,
                ProductCatalogFilterService.category("HEALTH")
                        .and(ProductCatalogFilterService.activeOnly())
                        .and(ProductCatalogFilterService.minCoverage(600_000.0))
        );
        assertEquals(1, filtered.size());
        assertEquals("PRD-HLT-02", filtered.get(0).getProductCode());

        List<String> badges = filterService.transform(filtered, ProductCatalogFilterService.PRODUCT_DISPLAY_PIPELINE);
        assertEquals(List.of("[IRDAI VERIFIED] CRITICAL CARE COMPREHENSIVE"), badges);
    }

    @Test
    void analyticsServiceComputesKpisClaimsRatioAndParallelBenchmark() throws CoverageLimitExceededException {
        Repository<Policy> policyRepo = new InMemoryRepository<>();
        Repository<InsuranceClaim> claimRepo = new InMemoryRepository<>();
        Repository<Settlement> settlementRepo = new InMemoryRepository<>();
        ClaimProcessingService claimService = new ClaimProcessingService(policyRepo, claimRepo, settlementRepo);

        ClaimsOfficer officer = new ClaimsOfficer("OFF-1", "Arjun", "arjun@ins.com", "9800000002", 500_000.0);
        Policyholder holder = new Policyholder("CUST-1", "Vikram", "vikram@ins.com", "9811122233", "PAN1", "Mumbai");
        HealthInsuranceProduct health = new HealthInsuranceProduct("PRD-HLT-01", "Health Shield", 500_000.0, 20_000.0, false, 1);
        MotorInsuranceProduct motor = new MotorInsuranceProduct("PRD-MOT-01", "Auto Protect", 750_000.0, 30_000.0, false, 1200);

        Policy p1 = new Policy("POL-HLT-101", holder, health, 500_000.0, 20_000.0, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        Policy p2 = new Policy("POL-MOT-102", holder, motor, 750_000.0, 30_000.0, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        policyRepo.saveAll(List.of(p1, p2));

        InsuranceClaim claim = claimService.submitClaim("POL-HLT-101", 10_000.0, "Clinic visit", LocalDate.of(2026, 3, 1), ClaimPriority.NORMAL);
        claimService.verifyAndAssessClaim(officer, claim.getClaimNumber(), 10_000.0, 0.0, "Valid");
        claimService.approveClaim(officer, claim.getClaimNumber(), 10_000.0, "Approved");
        claimService.settleClaim("SET-1", officer, claim.getClaimNumber(), 10_000.0);

        InsuranceAnalyticsService analytics = new InsuranceAnalyticsService();
        InsuranceAnalyticsService.PortfolioAnalyticsReport report =
                analytics.generatePortfolioReport(policyRepo.findAll(), claimRepo.findAll(), List.of(health, motor));

        assertEquals(2, report.totalPoliciesIssued());
        assertEquals(50_000.0, report.totalPremiumsCollected(), 0.01);
        assertEquals(10_000.0, report.totalClaimsSettled(), 0.01);
        assertEquals(20.0, report.claimsRatioPercent(), 0.01);
        assertEquals("Auto Protect, Health Shield", report.commaJoinedActiveProductNames());

        InsuranceAnalyticsService.ActuarialBenchmarkResult benchmark =
                analytics.benchmarkActuarialRiskScoring(policyRepo.findAll(), 200, 1, 2);
        assertEquals(benchmark.sequentialChecksum(), benchmark.parallelChecksum(), 1e-6);
    }

    @Test
    void policyTermCalculatorHandlesIstUtcAndGracePeriodAndOptional() {
        Repository<Policy> policyRepo = new InMemoryRepository<>();
        Policyholder holder = new Policyholder("CUST-1", "Sneha", "sneha@ins.com", "9822233344", "PAN2", "Ahmedabad");
        HealthInsuranceProduct health = new HealthInsuranceProduct("PRD-HLT-01", "Health Shield", 500_000.0, 15_000.0, false, 1);
        Policy policy = new Policy("POL-HLT-201", holder, health, 500_000.0, 15_000.0,
                LocalDate.of(2025, 3, 1), LocalDate.of(2026, 3, 1));
        policyRepo.save(policy);

        PolicyTermCalculatorService termService = new PolicyTermCalculatorService();
        ZonedDateTime duringGraceUtc = ZonedDateTime.of(2026, 3, 5, 10, 0, 0, 0, ZoneOffset.UTC);
        PolicyTermCalculatorService.PolicyTermSummary summary = termService.summarize(policy, duringGraceUtc);

        assertEquals(PolicyTermCalculatorService.RenewalStatus.IN_GRACE_PERIOD, summary.renewalStatus());
        assertEquals("2026-03-01T18:29Z", summary.expiryUtc().toString());
        assertTrue(termService.findPolicyByNumber(policyRepo, "POL-HLT-201").isPresent());
        assertThrows(PolicyNotFoundException.class, () -> termService.getPolicyOrThrow(policyRepo, "POL-MISSING"));
    }

    @Test
    void asyncWorkflowServiceChecksEligibilityAndRecoversFromNotificationFailure() {
        Repository<Policy> policyRepo = new InMemoryRepository<>();
        Policyholder holder = new Policyholder("CUST-1", "Rohan", "rohan@ins.com", "9833344455", "PAN3", "Delhi");
        HealthInsuranceProduct health = new HealthInsuranceProduct("PRD-HLT-01", "Health Shield", 500_000.0, 15_000.0, false, 1);
        Policy policy = new Policy("POL-HLT-301", holder, health, 500_000.0, 15_000.0,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        policyRepo.save(policy);

        InsuranceAsyncWorkflowService asyncService = new InsuranceAsyncWorkflowService();
        InsuranceAsyncWorkflowService.ClaimEligibilityResult eligibility = asyncService.checkClaimEligibilityAsync(
                policyRepo, "POL-HLT-301", LocalDate.of(2026, 6, 1), 100_000.0, 5L);
        assertTrue(eligibility.eligibleForClaimAmount());

        List<InsuranceAsyncWorkflowService.NotificationDeliveryResult> notifications =
                asyncService.sendBulkNotificationsAsync(List.of(
                        new InsuranceAsyncWorkflowService.NotificationRequest("rohan@ins.com", "POL-HLT-301", "Approved", false),
                        new InsuranceAsyncWorkflowService.NotificationRequest("bad@ins.com", "POL-HLT-301", "Retry", true)
                ), 5L);
        assertEquals(2, notifications.size());
        assertTrue(notifications.get(0).delivered());
        assertFalse(notifications.get(1).delivered());
        assertTrue(notifications.get(1).statusDetail().startsWith("Queued for retry"));
    }

    @Test
    void modernJava21RecordsSealedWorkflowAndTextBlocksWork() {
        PolicySummaryRecord summary = new PolicySummaryRecord(
                " POL-HLT-401 ", " Rohan Verma ", "health",
                BigDecimal.valueOf(500_000), BigDecimal.valueOf(15_000),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertEquals("POL-HLT-401", summary.policyNumber());
        assertEquals("HEALTH", summary.productCategory());

        ClaimWorkflowState state = new ClaimWorkflowState.Approved(
                "CLM-1001", BigDecimal.valueOf(100_000), "Meera Nair");
        assertTrue(InsuranceModernApiService.canProceedToSettlement(state));
        assertTrue(InsuranceModernApiService.summarizeClaimState(state).contains("APPROVED"));

        String email = InsuranceModernApiService.buildClaimNotificationEmail(summary, state);
        assertTrue(email.contains("Subject: Insurance Claim Update"));
        assertTrue(email.contains("24h Cashless Pre-Auth"));
    }

    @Test
    void motorFilterPositiveAndSealedRejectedValidationNegative() {
        ProductCatalogFilterService filterService = new ProductCatalogFilterService();
        List<InsuranceProduct> catalog = ProductCatalogFilterService.DEFAULT_CATALOG_SUPPLIER.get();

        // Positive: filter active MOTOR plans
        List<InsuranceProduct> motorPlans = filterService.filter(
                catalog,
                ProductCatalogFilterService.category("MOTOR").and(ProductCatalogFilterService.activeOnly())
        );
        assertFalse(motorPlans.isEmpty());
        assertTrue(motorPlans.stream().allMatch(p -> p.getProductCode().startsWith("PRD-MOT-")));

        // Positive: non-approved sealed states cannot proceed to settlement
        ClaimWorkflowState rejected = new ClaimWorkflowState.Rejected("CLM-2001", "  Waiting period  ");
        assertFalse(InsuranceModernApiService.canProceedToSettlement(rejected));

        // Negative: blank rejection reason is rejected by compact constructor
        assertThrows(IllegalArgumentException.class,
                () -> new ClaimWorkflowState.Rejected("CLM-2002", "   "));

        // Negative lookup: Optional is empty for absent policy number
        Repository<Policy> emptyRepo = new InMemoryRepository<>();
        PolicyTermCalculatorService termService = new PolicyTermCalculatorService();
        assertTrue(termService.findPolicyByNumber(emptyRepo, "POL-ABSENT").isEmpty());
    }
}
