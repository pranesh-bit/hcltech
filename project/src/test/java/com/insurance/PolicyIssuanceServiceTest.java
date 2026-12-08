package com.insurance;

import com.insurance.exception.DuplicateEntityException;
import com.insurance.exception.InvalidClaimStatusTransitionException;
import com.insurance.exception.UnauthorizedOfficerActionException;
import com.insurance.model.*;
import com.insurance.repository.InMemoryRepository;
import com.insurance.repository.Repository;
import com.insurance.service.PolicyIssuanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

class PolicyIssuanceServiceTest {

    private Repository<User> userRepo;
    private Repository<InsuranceProduct> productRepo;
    private Repository<Quote> quoteRepo;
    private Repository<Policy> policyRepo;
    private Repository<PremiumInstallment> installmentRepo;
    private PolicyIssuanceService service;

    private Admin admin;
    private Policyholder policyholder;
    private HealthInsuranceProduct healthProduct;

    @BeforeEach
    void setUp() {
        userRepo = new InMemoryRepository<>();
        productRepo = new InMemoryRepository<>();
        quoteRepo = new InMemoryRepository<>();
        policyRepo = new InMemoryRepository<>();
        installmentRepo = new InMemoryRepository<>();
        service = new PolicyIssuanceService(userRepo, productRepo, quoteRepo, policyRepo, installmentRepo);

        admin = new Admin("ADM-1", "Kavya", "kavya@insurance.com", "9999999999", "Catalog");
        policyholder = new Policyholder("CUST-101", "Pranesh Raj", "pranesh@example.com", "9845012345", "ABCDE1234F", "Chennai");
        userRepo.saveAll(List.of(admin, policyholder));

        healthProduct = new HealthInsuranceProduct("PRD-HLT-01", "Health Shield Plus", 500_000.0, 10_000.0, true, 1);
        service.registerProduct(admin, healthProduct);
    }

    @Test
    void nonAdminCannotRegisterOrUpdateProduct() {
        MotorInsuranceProduct motor = new MotorInsuranceProduct("PRD-MOT-01", "Auto Protect", 750_000.0, 12_000.0, true, 1500);
        assertThrows(UnauthorizedOfficerActionException.class, () -> service.registerProduct(policyholder, motor));
        assertThrows(UnauthorizedOfficerActionException.class, () -> service.updateProductRate(policyholder, "PRD-HLT-01", 15_000.0));
    }

    @Test
    void quoteCalculatesGstAndPreventsDuplicatePolicyIssuance() {
        Quote quote = service.generateQuote("QUO-1", policyholder.getId(), healthProduct.getProductCode());
        // 10,000 * 1.10 (rider) = 11,000; + 18% GST (1,980) = 12,980
        assertEquals(11_000.0, quote.getBaseAndRiderPremium(), 0.01);
        assertEquals(1_980.0, quote.getGstAmount(), 0.01);
        assertEquals(12_980.0, quote.getTotalQuotedPremium(), 0.01);

        service.acceptQuote("QUO-1");
        Policy policy = service.issuePolicyFromQuote("QUO-1", LocalDate.of(2026, 1, 1), 1, PolicyIssuanceService.InstallmentFrequency.QUARTERLY);

        assertTrue(policy.getPolicyNumber().startsWith("POL-HLT-"));
        assertEquals(4, service.getInstallmentsForPolicy(policy.getPolicyNumber()).size());
        assertEquals(InstallmentStatus.PAID, service.getInstallmentsForPolicy(policy.getPolicyNumber()).get(0).getStatus());
        assertEquals(InstallmentStatus.PENDING, service.getInstallmentsForPolicy(policy.getPolicyNumber()).get(1).getStatus());

        assertThrows(DuplicateEntityException.class,
                () -> service.issuePolicyFromQuote("QUO-1", LocalDate.of(2026, 1, 1), 1));
    }

    @Test
    void updatingCatalogRateDoesNotMutateIssuedPolicySnapshot() {
        Quote quote = service.generateQuote("QUO-2", policyholder.getId(), healthProduct.getProductCode());
        service.acceptQuote("QUO-2");
        Policy policy = service.issuePolicyFromQuote("QUO-2", LocalDate.of(2026, 2, 1), 1);
        double originalPolicyPremium = policy.getAnnualPremium();

        service.updateProductRate(admin, healthProduct.getProductCode(), 25_000.0);

        assertEquals(25_000.0, healthProduct.getBaseAnnualPremium(), 0.01);
        assertEquals(originalPolicyPremium, policy.getAnnualPremium(), 0.01);
        assertEquals("Health Shield Plus", policy.getProductNameSnapshot());
    }

    @Test
    void installmentPaymentAndChronologicalTimelineWork() {
        Quote q1 = service.generateQuote("QUO-10", policyholder.getId(), healthProduct.getProductCode());
        service.acceptQuote("QUO-10");
        Policy p1 = service.issuePolicyFromQuote("QUO-10", LocalDate.of(2026, 6, 1), 1, PolicyIssuanceService.InstallmentFrequency.MONTHLY);

        List<PremiumInstallment> installments = service.getInstallmentsForPolicy(p1.getPolicyNumber());
        assertEquals(12, installments.size());
        PremiumInstallment second = service.payInstallment(installments.get(1).getId());
        assertEquals(InstallmentStatus.PAID, second.getStatus());
        assertNotNull(second.getPaymentReference());

        Quote q2 = service.generateQuote("QUO-11", policyholder.getId(), healthProduct.getProductCode());
        service.acceptQuote("QUO-11");
        service.issuePolicyFromQuote("QUO-11", LocalDate.of(2026, 1, 15), 1);

        TreeMap<LocalDate, List<Policy>> timeline = service.getCustomerPoliciesTimeline(policyholder.getId());
        assertEquals(LocalDate.of(2026, 1, 15), timeline.firstKey());
        assertEquals(LocalDate.of(2026, 6, 1), timeline.lastKey());
    }

    @Test
    void cannotIssuePolicyFromUnacceptedQuote() {
        service.generateQuote("QUO-99", policyholder.getId(), healthProduct.getProductCode());
        assertThrows(InvalidClaimStatusTransitionException.class,
                () -> service.issuePolicyFromQuote("QUO-99", LocalDate.of(2026, 3, 1), 1));
    }
}
