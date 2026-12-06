package com.insurance.app;

import com.insurance.constants.InsuranceConstants;
import com.insurance.exception.CoverageLimitExceededException;
import com.insurance.model.*;
import com.insurance.repository.InMemoryRepository;
import com.insurance.repository.Repository;
import com.insurance.service.*;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

/**
 * End-to-end console runner for the Insurance Policy & Claims Management System.
 * Demonstrates FR1-FR8 alongside Day-09 through Day-17 integrated capabilities.
 */
public class InsuranceSystemApplication {

    public static void main(String[] args) throws CoverageLimitExceededException {
        System.out.println("================================================================================");
        System.out.println("   Insurance Policy & Claims Management System — Integrated Platform Runner");
        System.out.println("================================================================================");

        Repository<User> userRepo = new InMemoryRepository<>();
        Repository<InsuranceProduct> productRepo = new InMemoryRepository<>();
        Repository<Quote> quoteRepo = new InMemoryRepository<>();
        Repository<Policy> policyRepo = new InMemoryRepository<>();
        Repository<PremiumInstallment> installmentRepo = new InMemoryRepository<>();
        Repository<InsuranceClaim> claimRepo = new InMemoryRepository<>();
        Repository<Settlement> settlementRepo = new InMemoryRepository<>();

        Admin admin = new Admin("ADM-01", "Kavya Nair", "kavya.nair@insurance.com", "9800000001", "Underwriting");
        ClaimsOfficer officer = new ClaimsOfficer("OFF-01", "Arjun Mehta", "arjun.mehta@insurance.com", "9800000002", 1_000_000.0);
        Policyholder holder = new Policyholder(
                InsuranceConstants.SAMPLE_POLICYHOLDERS[0][0],
                InsuranceConstants.SAMPLE_POLICYHOLDERS[0][1],
                InsuranceConstants.SAMPLE_POLICYHOLDERS[0][2],
                InsuranceConstants.SAMPLE_POLICYHOLDERS[0][3],
                InsuranceConstants.SAMPLE_POLICYHOLDERS[0][4],
                InsuranceConstants.SAMPLE_POLICYHOLDERS[0][5]
        );
        userRepo.saveAll(List.of(admin, officer, holder));

        PolicyIssuanceService policyService = new PolicyIssuanceService(
                userRepo, productRepo, quoteRepo, policyRepo, installmentRepo);
        ClaimProcessingService claimService = new ClaimProcessingService(
                policyRepo, claimRepo, settlementRepo);

        // 1. FR1: Register polymorphic products & filter catalog (Day 13)
        HealthInsuranceProduct healthPlan = new HealthInsuranceProduct(
                "PRD-HLT-01", "Health Shield Plus", 500_000.0, 12_500.0, true, 2);
        MotorInsuranceProduct motorPlan = new MotorInsuranceProduct(
                "PRD-MOT-01", "Auto Protect Bumper-to-Bumper", 750_000.0, 14_800.0, true, 1498);
        LifeInsuranceProduct lifePlan = new LifeInsuranceProduct(
                "PRD-LIF-01", "Term Life Secure 1 Crore", 10_000_000.0, 18_500.0, true, false);
        policyService.registerProduct(admin, healthPlan);
        policyService.registerProduct(admin, motorPlan);
        policyService.registerProduct(admin, lifePlan);

        ProductCatalogFilterService filterService = new ProductCatalogFilterService();
        List<InsuranceProduct> affordableHealth = filterService.filter(
                productRepo.findAll(),
                ProductCatalogFilterService.category("HEALTH")
                        .and(ProductCatalogFilterService.activeOnly())
                        .and(ProductCatalogFilterService.minCoverage(300_000.0))
        );
        System.out.println("\n[1] Filtered Active Health Products (Day 13): " + affordableHealth.size());

        // 2. FR2-FR4: Quote -> Accept -> Issue Policy -> Quarterly Installments
        Quote quote = policyService.generateQuote("QUO-101", holder.getId(), healthPlan.getProductCode());
        policyService.acceptQuote(quote.getQuoteId());
        Policy policy = policyService.issuePolicyFromQuote(
                quote.getQuoteId(), LocalDate.now().minusDays(30), 1, PolicyIssuanceService.InstallmentFrequency.QUARTERLY);
        System.out.println("[2] Issued Policy: " + policy);
        System.out.println("    Installments generated: " + policyService.getInstallmentsForPolicy(policy.getPolicyNumber()).size());

        // 3. FR5-FR7: Submit Claim, Attach Document, Assess, Approve, Settle
        InsuranceClaim claim = claimService.submitClaim(
                policy.getPolicyNumber(), 120_000.0, "Emergency hospitalization", LocalDate.now().minusDays(5), ClaimPriority.URGENT);
        claimService.attachDocument(claim.getClaimNumber(), "discharge-summary.pdf", "Medical Report", 240_000L);
        claimService.verifyAndAssessClaim(officer, claim.getClaimNumber(), 110_000.0, 10_000.0, "Verified medical bills");
        claimService.approveClaim(officer, claim.getClaimNumber(), 100_000.0, "Approved after deductible");
        Settlement settlement = claimService.settleClaim("SET-01", officer, claim.getClaimNumber(), 100_000.0);
        System.out.println("[3] Claim Settled: " + settlement + " | Remaining Coverage: INR " + policy.getRemainingCoverage());

        // 4. Day 15: java.time Policy Term Summary (IST <-> UTC)
        PolicyTermCalculatorService termService = new PolicyTermCalculatorService();
        PolicyTermCalculatorService.PolicyTermSummary termSummary = termService.summarize(policy, ZonedDateTime.now(PolicyTermCalculatorService.IST_ZONE));
        System.out.println("[4] Policy Term (Day 15): Status=" + termSummary.renewalStatus()
                + ", DaysRemaining=" + termSummary.daysRemaining()
                + ", ExpiryUTC=" + termSummary.expiryUtc());

        // 5. Day 16: CompletableFuture Parallel Eligibility + Notifications
        InsuranceAsyncWorkflowService asyncService = new InsuranceAsyncWorkflowService();
        InsuranceAsyncWorkflowService.ClaimEligibilityResult eligibility = asyncService.checkClaimEligibilityAsync(
                policyRepo, policy.getPolicyNumber(), LocalDate.now(), 50_000.0, 20L);
        System.out.println("[5] Async Claim Eligibility (Day 16): " + eligibility.summary());

        // 6. Day 17: Java 21 Sealed State + Record + Text Block Notification
        ClaimWorkflowState state = InsuranceModernApiService.toWorkflowState(claim, officer.getName(), settlement.getPaymentReference());
        String email = InsuranceModernApiService.buildClaimNotificationEmail(PolicySummaryRecord.fromPolicy(policy), state);
        System.out.println("\n[6] Modern Java 21 Notification (Day 17):\n" + email);

        // 7. Day 14 & FR8: Portfolio Analytics & Claims Ratio
        InsuranceAnalyticsService analyticsService = new InsuranceAnalyticsService();
        InsuranceAnalyticsService.PortfolioAnalyticsReport report = analyticsService.generatePortfolioReport(
                policyRepo.findAll(), claimRepo.findAll(), productRepo.findAll());
        System.out.printf("[7] FR8 Analytics Report: Policies=%d | Premiums=INR %.2f | Settled=INR %.2f | ClaimsRatio=%.2f%%%n",
                report.totalPoliciesIssued(), report.totalPremiumsCollected(), report.totalClaimsSettled(), report.claimsRatioPercent());
        for (Map.Entry<String, Double> entry : report.premiumsByCategory().entrySet()) {
            System.out.printf("    Category %-8s -> INR %.2f%n", entry.getKey(), entry.getValue());
        }
    }
}
