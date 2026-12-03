package com.insurance.claims.service;

import com.insurance.claims.exception.DuplicateEntityException;
import com.insurance.claims.exception.InvalidClaimStateException;
import com.insurance.claims.exception.PolicyNotFoundException;
import com.insurance.claims.model.*;
import com.insurance.claims.repository.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Core Flow 1 Service: Product discovery, quote generation, quote acceptance,
 * duplicate-free policy issuance, renewal, and chronological policy schedule tracking.
 */
public class PolicyIssuanceService {

    private static final int DEFAULT_QUOTE_VALIDITY_DAYS = 30;

    private final Repository<User, String> userRepository;
    private final Repository<InsuranceProduct, String> productRepository;
    private final Repository<Quote, String> quoteRepository;
    private final Repository<Policy, String> policyRepository;
    private final Set<String> issuedPolicyNumbers = new HashSet<>();
    private final Set<String> quotesWithPolicy = new HashSet<>();
    private int policySequence = 1000;

    public PolicyIssuanceService(
            Repository<User, String> userRepository,
            Repository<InsuranceProduct, String> productRepository,
            Repository<Quote, String> quoteRepository,
            Repository<Policy, String> policyRepository
    ) {
        this.userRepository = Objects.requireNonNull(userRepository, "User repository is required");
        this.productRepository = Objects.requireNonNull(productRepository, "Product repository is required");
        this.quoteRepository = Objects.requireNonNull(quoteRepository, "Quote repository is required");
        this.policyRepository = Objects.requireNonNull(policyRepository, "Policy repository is required");
    }

    public List<InsuranceProduct> findActiveProductsByType(ProductType type) {
        Objects.requireNonNull(type, "Product type cannot be null");
        return productRepository.findMatching(p -> p.isActive() && p.getProductType() == type);
    }

    public Quote generateQuote(String quoteId, String customerId, String productId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new PolicyNotFoundException("Customer not found: " + customerId));
        if (customer.getRole() != UserRole.POLICYHOLDER) {
            throw new InvalidClaimStateException("Quotes can only be generated for POLICYHOLDER users: " + customerId);
        }

        InsuranceProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new PolicyNotFoundException("Insurance product not found: " + productId));
        if (!product.isActive()) {
            throw new InvalidClaimStateException("Cannot quote inactive product: " + productId);
        }

        BigDecimal quotedPremium = product.calculateAnnualPremium();
        LocalDateTime validUntil = LocalDateTime.now().plusDays(DEFAULT_QUOTE_VALIDITY_DAYS);
        Quote quote = new Quote(quoteId, customer, product, quotedPremium, validUntil);
        return quoteRepository.save(quote);
    }

    public Quote acceptQuote(String quoteId) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteId));
        if (quote.getValidUntil().isBefore(LocalDateTime.now())) {
            quote.markExpired();
            throw new InvalidClaimStateException("Cannot accept expired quote: " + quoteId);
        }
        try {
            quote.accept();
        } catch (IllegalStateException ex) {
            throw new InvalidClaimStateException(ex.getMessage());
        }
        return quote;
    }

    public Quote rejectQuote(String quoteId) {
        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteId));
        try {
            quote.reject();
        } catch (IllegalStateException ex) {
            throw new InvalidClaimStateException(ex.getMessage());
        }
        return quote;
    }

    /**
     * Issues a new ACTIVE policy from an ACCEPTED quote after simulated payment confirmation.
     * Enforces one-policy-per-quote and unique policy number invariants.
     */
    public Policy issuePolicyFromQuote(String policyId, String quoteId, LocalDate startDate, int termYears) {
        Objects.requireNonNull(startDate, "Start date cannot be null");
        if (termYears <= 0) {
            throw new IllegalArgumentException("Policy term years must be positive");
        }

        Quote quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteId));
        if (quote.getStatus() != QuoteStatus.ACCEPTED) {
            throw new InvalidClaimStateException(
                    "Policy can only be issued from an ACCEPTED quote; current status: " + quote.getStatus());
        }
        if (quotesWithPolicy.contains(quoteId)) {
            throw new DuplicateEntityException("A policy has already been issued for quote: " + quoteId);
        }

        String policyNumber = generateUniquePolicyNumber(quote.getProduct().getProductType());
        LocalDate endDate = startDate.plusYears(termYears);

        Policy policy = new Policy(
                policyId,
                policyNumber,
                quote.getId(),
                quote.getCustomer(),
                quote.getProduct(),
                quote.getProduct().getCoverageLimit(),
                quote.getQuotedPremium(),
                startDate,
                endDate
        );

        quotesWithPolicy.add(quoteId);
        return policyRepository.save(policy);
    }

    public Policy renewPolicy(String policyId, int additionalYears) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyId));
        try {
            policy.renewForYears(additionalYears);
        } catch (IllegalStateException ex) {
            throw new InvalidClaimStateException(ex.getMessage());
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
                p -> p.getCustomer().getId().equals(customerId));
        for (Policy policy : customerPolicies) {
            timeline.computeIfAbsent(policy.getStartDate(), k -> new ArrayList<>()).add(policy);
        }
        return timeline;
    }

    private String generateUniquePolicyNumber(ProductType type) {
        String prefix = switch (type) {
            case HEALTH -> "POL-HLT-";
            case MOTOR -> "POL-MOT-";
            case LIFE -> "POL-LIF-";
        };
        String candidate;
        do {
            policySequence++;
            candidate = prefix + policySequence;
        } while (!issuedPolicyNumbers.add(candidate));
        return candidate;
    }
}
