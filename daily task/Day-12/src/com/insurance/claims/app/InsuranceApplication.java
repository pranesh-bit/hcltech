package com.insurance.claims.app;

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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Console application demonstrating the Day 12 A1 Core Java Practical assessment
 * for the Insurance Policy & Claims Management System.
 */
public class InsuranceApplication {

    private final Repository<User, String> userRepo = new InMemoryRepository<>();
    private final Repository<InsuranceProduct, String> productRepo = new InMemoryRepository<>();
    private final Repository<Quote, String> quoteRepo = new InMemoryRepository<>();
    private final Repository<Policy, String> policyRepo = new InMemoryRepository<>();
    private final Repository<Claim, String> claimRepo = new InMemoryRepository<>();
    private final Repository<Settlement, String> settlementRepo = new InMemoryRepository<>();

    private final PolicyIssuanceService policyService =
            new PolicyIssuanceService(userRepo, productRepo, quoteRepo, policyRepo);
    private final ClaimProcessingService claimService =
            new ClaimProcessingService(policyRepo, claimRepo, settlementRepo);

    public static void main(String[] args) {
        InsuranceApplication app = new InsuranceApplication();
        app.seedData();

        if (args.length > 0 && args[0].equalsIgnoreCase("--interactive")) {
            app.runInteractiveMenu();
        } else {
            app.runAutomatedDemonstration();
        }
    }

    public void seedData() {
        userRepo.save(new User("CUST-101", "Pranesh Raj", "pranesh.raj@insurance.com", "9845012345", UserRole.POLICYHOLDER));
        userRepo.save(new User("CUST-102", "Anita Sharma", "anita.sharma@insurance.com", "9876543210", UserRole.POLICYHOLDER));
        userRepo.save(new User("AGT-201", "Vikram Malhotra", "vikram.agent@insurance.com", "9811122233", UserRole.AGENT));
        userRepo.save(new User("OFF-301", "Priya Nair", "priya.officer@insurance.com", "9822233344", UserRole.CLAIMS_OFFICER));
        userRepo.save(new User("ADM-401", "Karthik Raja", "karthik.admin@insurance.com", "9833344455", UserRole.ADMIN));

        productRepo.saveAll(List.of(
                new HealthInsuranceProduct(
                        "PRD-HLT-01", "Health Shield Plus",
                        "Comprehensive family hospitalization cover",
                        new BigDecimal("500000.00"), new BigDecimal("12500.00"),
                        Set.of("Cashless Hospitalization", "Daycare Procedures", "Critical Illness Rider"),
                        true, true, 4500),
                new MotorInsuranceProduct(
                        "PRD-MOT-01", "Auto Protect Bumper-to-Bumper",
                        "Zero-depreciation four-wheeler comprehensive policy",
                        new BigDecimal("750000.00"), new BigDecimal("14800.00"),
                        Set.of("Zero Depreciation", "Roadside Assistance", "Engine Protect"),
                        true, "FOUR_WHEELER", true),
                new LifeInsuranceProduct(
                        "PRD-LIF-01", "Term Life Secure 1 Crore",
                        "Pure term protection with accidental benefit",
                        new BigDecimal("10000000.00"), new BigDecimal("18500.00"),
                        Set.of("Level Term Cover", "Accidental Death Rider"),
                        true, 20, true)
        ));
    }

    public void runAutomatedDemonstration() {
        System.out.println("================================================================================");
        System.out.println("   Insurance Policy & Claims Management System — A1 Core Java Assessment        ");
        System.out.println("================================================================================");

        LocalDate today = LocalDate.now();

        // -------------------------------------------------------------------------
        // CORE FLOW 1: Product Discovery, Quote Generation & Policy Issuance
        // -------------------------------------------------------------------------
        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.println(" [CORE FLOW 1] Quote Generation, Acceptance & Duplicate-Free Policy Issuance");
        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("1. Active HEALTH products in catalog:");
        for (InsuranceProduct product : policyService.findActiveProductsByType(ProductType.HEALTH)) {
            System.out.printf("   - %s | Polymorphic Annual Premium: INR %s | Benefits: %s%n",
                    product.getProductName(), product.calculateAnnualPremium(), product.getCoverageBenefits());
        }

        System.out.println("\n2. Generating and accepting quotes for Policyholder CUST-101 (Pranesh Raj)...");
        Quote healthQuote = policyService.generateQuote("QUO-101", "CUST-101", "PRD-HLT-01");
        policyService.acceptQuote("QUO-101");
        Policy healthPolicy = policyService.issuePolicyFromQuote("POL-101", "QUO-101", today.minusDays(15), 1);
        System.out.println("   [SUCCESS] Issued: " + healthPolicy);

        Quote motorQuote = policyService.generateQuote("QUO-102", "CUST-101", "PRD-MOT-01");
        policyService.acceptQuote("QUO-102");
        Policy motorPolicy = policyService.issuePolicyFromQuote("POL-102", "QUO-102", today.minusDays(5), 1);
        System.out.println("   [SUCCESS] Issued: " + motorPolicy);

        System.out.println("\n3. Attempting duplicate policy issuance from same quote QUO-101...");
        try {
            policyService.issuePolicyFromQuote("POL-DUP", "QUO-101", today, 1);
        } catch (DuplicateEntityException e) {
            System.out.println("   [EXPECTED EXCEPTION CAUGHT]: " + e.getMessage());
        }

        System.out.println("\n4. Customer CUST-101 Chronological Policy Timeline (TreeMap):");
        policyService.getCustomerPoliciesTimeline("CUST-101")
                .forEach((date, policies) -> policies.forEach(p ->
                        System.out.printf("   Start %s -> %s (%s)%n", date, p.getPolicyNumber(), p.getProduct().getProductName())));

        // -------------------------------------------------------------------------
        // CORE FLOW 2: Claim Submission, Coverage Rules, PriorityQueue & Settlement
        // -------------------------------------------------------------------------
        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.println(" [CORE FLOW 2] Claim Submission, Coverage Validation, Officer Queue & Settlement");
        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("1. Submitting NORMAL Health claim (INR 120000) and URGENT Motor accident claim (INR 200000)...");
        try {
            Claim c1 = claimService.submitClaim(
                    "CLM-ID-1", "POL-101", new BigDecimal("120000.00"),
                    "Hospitalization for appendectomy", today.minusDays(3), ClaimPriority.NORMAL);
            Claim c2 = claimService.submitClaim(
                    "CLM-ID-2", "POL-102", new BigDecimal("200000.00"),
                    "Front bumper and headlight collision repair", today.minusDays(1), ClaimPriority.URGENT);
            System.out.println("   [SUBMITTED] " + c1);
            System.out.println("   [SUBMITTED] " + c2);
        } catch (CoverageLimitExceededException e) {
            System.err.println("   [UNEXPECTED COVERAGE ERROR]: " + e.getMessage());
        }

        System.out.println("\n2. Attempting claim exceeding remaining sum insured (INR 900000 on INR 500000 cover)...");
        try {
            claimService.submitClaim(
                    "CLM-ID-OVR", "POL-101", new BigDecimal("900000.00"),
                    "Major surgery claim", today, ClaimPriority.HIGH);
        } catch (CoverageLimitExceededException e) {
            System.out.println("   [EXPECTED CHECKED EXCEPTION CAUGHT]: " + e.getMessage());
        }

        System.out.println("\n3. Attempting claim with incident date outside policy coverage period...");
        try {
            claimService.submitClaim(
                    "CLM-ID-OLD", "POL-101", new BigDecimal("25000.00"),
                    "Pre-policy clinic visit", today.minusDays(40), ClaimPriority.LOW);
        } catch (InvalidClaimStateException | CoverageLimitExceededException e) {
            System.out.println("   [EXPECTED EXCEPTION CAUGHT]: " + e.getMessage());
        }

        System.out.println("\n4. Inspecting Claims Officer PriorityQueue (URGENT must precede NORMAL):");
        List<Claim> queueSnapshot = claimService.getQueuedClaimsSnapshot();
        for (int i = 0; i < queueSnapshot.size(); i++) {
            Claim q = queueSnapshot.get(i);
            System.out.printf("   Queue #%d: %s | Policy=%s | Priority=%s | Amount=INR %s%n",
                    i + 1, q.getClaimNumber(), q.getPolicyId(), q.getPriority(), q.getClaimAmount());
        }

        System.out.println("\n5. Policyholder attempts to approve own claim (RBAC check)...");
        User policyholder = userRepo.findById("CUST-101").orElseThrow();
        try {
            claimService.reviewAndApproveNext(policyholder, new BigDecimal("150000.00"), "Self approval");
        } catch (UnauthorizedOfficerActionException e) {
            System.out.println("   [EXPECTED RBAC EXCEPTION CAUGHT]: " + e.getMessage());
        } catch (CoverageLimitExceededException e) {
            System.err.println(e.getMessage());
        }

        System.out.println("\n6. Claims Officer (Priya Nair) partially approves URGENT claim & records settlement...");
        User officer = userRepo.findById("OFF-301").orElseThrow();
        try {
            Claim approvedMotor = claimService.reviewAndApproveNext(
                    officer, new BigDecimal("175000.00"), "Approved after standard deductible");
            System.out.println("   [DECISION] " + approvedMotor);

            Settlement settlement = claimService.settleClaim(
                    "SET-101", officer, approvedMotor.getId(), new BigDecimal("175000.00"));
            System.out.println("   [SETTLED] " + settlement);
            System.out.println("   Updated Claim Status: " + approvedMotor.getStatus());
            System.out.println("   Remaining Available Coverage on POL-102: INR "
                    + claimService.getAvailableCoverage("POL-102"));
        } catch (CoverageLimitExceededException | PolicyNotFoundException e) {
            System.err.println("   [ERROR]: " + e.getMessage());
        }

        System.out.println("\n================================================================================");
        System.out.println("   A1 Core Java Practical Verification Completed Successfully!                  ");
        System.out.println("================================================================================");
    }

    private void runInteractiveMenu() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Interactive menu active. Enter 1 to run Insurance demo, 0 to exit.");
        while (true) {
            System.out.print("> ");
            String choice = scanner.nextLine();
            if ("1".equals(choice)) {
                runAutomatedDemonstration();
            } else if ("0".equals(choice)) {
                break;
            }
        }
    }
}
