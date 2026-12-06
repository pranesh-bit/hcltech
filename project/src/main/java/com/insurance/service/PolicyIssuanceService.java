package com.insurance.service;

import com.insurance.constants.InsuranceConstants;
import com.insurance.exception.DuplicateEntityException;
import com.insurance.exception.InvalidClaimStatusTransitionException;
import com.insurance.exception.PolicyNotFoundException;
import com.insurance.exception.UnauthorizedOfficerActionException;
import com.insurance.model.*;
import com.insurance.repository.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Core Flow 1 Service (FR1-FR4):
 * - Product catalog management (Admin RBAC) & active product discovery
 * - Itemized quote generation with polymorphic premiums, 18% GST & 30-day validity
 * - Duplicate-free policy issuance preserving historical coverage snapshots (NFR-1, NFR-4)
 * - Premium installment schedule generation & simulated payments (FR4)
 * - Chronological customer policy timeline via {@link TreeMap}
 */
public class PolicyIssuanceService {

    public enum InstallmentFrequency {
        ANNUAL(1),
        QUARTERLY(4),
        MONTHLY(12);

        private final int count;

        InstallmentFrequency(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }
    }

    private final Repository<User> userRepository;
    private final Repository<InsuranceProduct> productRepository;
    private final Repository<Quote> quoteRepository;
    private final Repository<Policy> policyRepository;
    private final Repository<PremiumInstallment> installmentRepository;

    private final Set<String> issuedPolicyNumbers = new HashSet<>();
    private final Set<String> quotesWithPolicy = new HashSet<>();
    private int policySequence = 1000;
    private int installmentSequence = 0;
    private int paymentRefSequence = 7000;

    public PolicyIssuanceService(
            Repository<User> userRepository,
            Repository<InsuranceProduct> productRepository,
            Repository<Quote> quoteRepository,
            Repository<Policy> policyRepository,
            Repository<PremiumInstallment> installmentRepository
    ) {
        this.userRepository = Objects.requireNonNull(userRepository, "User repository is required");
        this.productRepository = Objects.requireNonNull(productRepository, "Product repository is required");
        this.quoteRepository = Objects.requireNonNull(quoteRepository, "Quote repository is required");
        this.policyRepository = Objects.requireNonNull(policyRepository, "Policy repository is required");
        this.installmentRepository = Objects.requireNonNull(installmentRepository, "Installment repository is required");
    }

    /**
     * FR1: Admin adds a new insurance product to the catalog.
     */
    public InsuranceProduct registerProduct(User actor, InsuranceProduct product) {
        enforceRole(actor, UserRole.ADMIN, "Only ADMIN users can register insurance products");
        Objects.requireNonNull(product, "Product cannot be null");
        if (productRepository.existsById(product.getProductCode())) {
            throw new DuplicateEntityException("Product already exists: " + product.getProductCode());
        }
        return productRepository.save(product);
    }

    /**
     * FR1 & NFR-4: Admin updates catalog base premium without mutating existing issued policies.
     */
    public InsuranceProduct updateProductRate(User actor, String productCode, double newBaseAnnualPremium) {
        enforceRole(actor, UserRole.ADMIN, "Only ADMIN users can update catalog product rates");
        InsuranceProduct product = productRepository.findById(productCode)
                .orElseThrow(() -> new PolicyNotFoundException("Insurance product not found: " + productCode));
        product.setBaseAnnualPremium(newBaseAnnualPremium);
        return product;
    }

    public List<InsuranceProduct> findActiveProductsByType(ProductType type) {
        Objects.requireNonNull(type, "Product type cannot be null");
        return productRepository.findMatching(
                p -> p.isActive() && p.getCategory().equalsIgnoreCase(type.name()));
    }

    /**
     * FR2: Generates an itemized quote with polymorphic calculation, 18% GST, and 30-day validity.
     */
    public Quote generateQuote(String quoteId, String customerId, String productCode) {
        if (quoteRepository.existsById(quoteId)) {
            throw new DuplicateEntityException("Quote ID already exists: " + quoteId);
        }
        User user = userRepository.findById(customerId)
                .orElseThrow(() -> new PolicyNotFoundException("Customer not found: " + customerId));
        if (!(user instanceof Policyholder policyholder)) {
            throw new InvalidClaimStatusTransitionException(
                    "Quotes can only be generated for POLICYHOLDER users: " + customerId);
        }

        InsuranceProduct product = productRepository.findById(productCode)
                .orElseThrow(() -> new PolicyNotFoundException("Insurance product not found: " + productCode));
        if (!product.isActive()) {
            throw new InvalidClaimStatusTransitionException("Cannot quote inactive product: " + productCode);
        }

        double baseAndRider = Math.round(product.calculateAnnualPremium() * 100.0) / 100.0;
        LocalDateTime validUntil = LocalDateTime.now().plusDays(InsuranceConstants.QUOTE_VALIDITY_DAYS);
        Quote quote = new Quote(quoteId, policyholder, product, baseAndRider, validUntil);
        return quoteRepository.save(quote);
    }

    public Quote acceptQuote(String quoteId) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteId));
        if (quote.isExpired(LocalDateTime.now())) {
            quote.markExpired();
            throw new InvalidClaimStatusTransitionException("Cannot accept expired quote: " + quoteId);
        }
        try {
            quote.accept();
        } catch (IllegalStateException ex) {
            throw new InvalidClaimStatusTransitionException(ex.getMessage());
        }
        return quote;
    }

    public Quote rejectQuote(String quoteId) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteId));
        try {
            quote.reject();
        } catch (IllegalStateException ex) {
            throw new InvalidClaimStatusTransitionException(ex.getMessage());
        }
        return quote;
    }

    /**
     * FR3: Converts an ACCEPTED quote into an ACTIVE Policy with a globally unique policy number
     * and generates its premium installment schedule (FR4).
     */
    public Policy issuePolicyFromQuote(
            String quoteId,
            LocalDate startDate,
            int termYears,
            InstallmentFrequency frequency
    ) {
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(frequency, "Installment frequency cannot be null");
        if (termYears <= 0) {
            throw new IllegalArgumentException("Policy term years must be positive");
        }

        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteId));
        if (quote.getStatus() != QuoteStatus.ACCEPTED) {
            throw new InvalidClaimStatusTransitionException(
                    "Policy can only be issued from an ACCEPTED quote; current status: " + quote.getStatus());
        }
        if (quotesWithPolicy.contains(quoteId)) {
            throw new DuplicateEntityException("A policy has already been issued for quote: " + quoteId);
        }

        String policyNumber = generateUniquePolicyNumber(quote.getProduct().getProductType());
        LocalDate endDate = startDate.plusYears(termYears);

        Policy policy = new Policy(
                policyNumber,
                quote.getQuoteId(),
                quote.getPolicyholder(),
                quote.getProduct(),
                quote.getProduct().getSumInsured(),
                quote.getTotalQuotedPremium(),
                startDate,
                endDate
        );

        quotesWithPolicy.add(quoteId);
        quote.getPolicyholder().addPolicyNumber(policyNumber);
        policyRepository.save(policy);
        generateInstallmentSchedule(policy, frequency);
        return policy;
    }

    /**
     * Overload defaulting to ANNUAL installment schedule.
     */
    public Policy issuePolicyFromQuote(String quoteId, LocalDate startDate, int termYears) {
        return issuePolicyFromQuote(quoteId, startDate, termYears, InstallmentFrequency.ANNUAL);
    }

    /**
     * Registers a pre-existing/seeded policy while preserving uniqueness guarantees.
     */
    public Policy registerExistingPolicy(Policy policy) {
        Objects.requireNonNull(policy, "Policy cannot be null");
        if (!issuedPolicyNumbers.add(policy.getPolicyNumber()) || policyRepository.existsById(policy.getPolicyNumber())) {
            throw new DuplicateEntityException("Duplicate policy number: " + policy.getPolicyNumber());
        }
        policy.getPolicyholder().addPolicyNumber(policy.getPolicyNumber());
        return policyRepository.save(policy);
    }

    /**
     * FR4: Generates scheduled premium installments for an issued policy.
     */
    public List<PremiumInstallment> generateInstallmentSchedule(Policy policy, InstallmentFrequency frequency) {
        Objects.requireNonNull(policy, "Policy cannot be null");
        Objects.requireNonNull(frequency, "Installment frequency cannot be null");

        int count = frequency.getCount();
        int monthsInterval = 12 / count;
        double perInstallment = Math.round((policy.getAnnualPremium() / count) * 100.0) / 100.0;
        List<PremiumInstallment> created = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            double amount = (i == count)
                    ? Math.round((policy.getAnnualPremium() - perInstallment * (count - 1)) * 100.0) / 100.0
                    : perInstallment;
            LocalDate dueDate = policy.getStartDate().plusMonths((long) (i - 1) * monthsInterval);
            String id = String.format("INST-%s-%d-%d", policy.getPolicyNumber(), i, ++installmentSequence);
            PremiumInstallment installment = new PremiumInstallment(id, policy.getPolicyNumber(), i, dueDate, amount);
            if (i == 1) {
                installment.markPaid("PAY-INIT-" + (++paymentRefSequence));
            }
            installmentRepository.save(installment);
            created.add(installment);
        }
        return Collections.unmodifiableList(created);
    }

    public List<PremiumInstallment> getInstallmentsForPolicy(String policyNumber) {
        Objects.requireNonNull(policyNumber, "Policy number cannot be null");
        return installmentRepository.findMatching(i -> i.getPolicyNumber().equals(policyNumber));
    }

    /**
     * FR4: Simulates payment of a pending/overdue installment and returns the generated payment reference.
     */
    public PremiumInstallment payInstallment(String installmentId) {
        PremiumInstallment installment = installmentRepository.findById(installmentId)
                .orElseThrow(() -> new PolicyNotFoundException("Installment not found: " + installmentId));
        String reference = "PAY-" + (++paymentRefSequence);
        installment.markPaid(reference);
        return installment;
    }

    public Policy renewPolicy(String policyNumber, int additionalYears) {
        Policy policy = policyRepository.findById(policyNumber)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyNumber));
        try {
            policy.renewForYears(additionalYears);
        } catch (IllegalStateException ex) {
            throw new InvalidClaimStatusTransitionException(ex.getMessage());
        }
        return policy;
    }

    /**
     * Returns customer policies ordered chronologically by start date using {@link TreeMap}.
     */
    public TreeMap<LocalDate, List<Policy>> getCustomerPoliciesTimeline(String customerId) {
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        TreeMap<LocalDate, List<Policy>> timeline = new TreeMap<>();
        List<Policy> customerPolicies = policyRepository.findMatching(
                p -> p.getPolicyholder().getId().equals(customerId));
        for (Policy policy : customerPolicies) {
            timeline.computeIfAbsent(policy.getStartDate(), k -> new ArrayList<>()).add(policy);
        }
        return timeline;
    }

    private void enforceRole(User actor, UserRole requiredRole, String errorMessage) {
        Objects.requireNonNull(actor, "Actor user cannot be null");
        if (actor.getUserRole() != requiredRole) {
            throw new UnauthorizedOfficerActionException(errorMessage);
        }
    }

    private String generateUniquePolicyNumber(ProductType type) {
        String prefix = switch (type) {
            case HEALTH -> InsuranceConstants.POLICY_PREFIX + "-HLT-";
            case MOTOR -> InsuranceConstants.POLICY_PREFIX + "-MOT-";
            case LIFE -> InsuranceConstants.POLICY_PREFIX + "-LIF-";
        };
        String candidate;
        do {
            policySequence++;
            candidate = prefix + policySequence;
        } while (!issuedPolicyNumbers.add(candidate) || policyRepository.existsById(candidate));
        return candidate;
    }
}
