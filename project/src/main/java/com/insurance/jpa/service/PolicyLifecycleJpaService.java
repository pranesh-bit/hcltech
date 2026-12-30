package com.insurance.jpa.service;

import com.insurance.api.dto.CustomerDtos.CreateCustomerRequest;
import com.insurance.api.dto.CustomerDtos.CustomerResponse;
import com.insurance.api.dto.PolicyDtos.*;
import com.insurance.config.InsuranceBeanConfig.ReferenceTokenGenerator;
import com.insurance.constants.InsuranceConstants;
import com.insurance.exception.BusinessRuleException;
import com.insurance.exception.DuplicateEntityException;
import com.insurance.exception.InvalidClaimStatusTransitionException;
import com.insurance.exception.PolicyNotFoundException;
import com.insurance.jpa.entity.CustomerEntity;
import com.insurance.jpa.entity.PolicyEntity;
import com.insurance.jpa.entity.ProductEntity;
import com.insurance.jpa.entity.QuoteEntity;
import com.insurance.jpa.repository.CustomerJpaRepository;
import com.insurance.jpa.repository.PolicyJpaRepository;
import com.insurance.jpa.repository.QuoteJpaRepository;
import com.insurance.model.PolicyStatus;
import com.insurance.model.QuoteStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Coordinates Customer, Quote, and Policy lifecycle operations for the MVP monolith.
 */
@Service
public class PolicyLifecycleJpaService {

    private static final Logger log = LoggerFactory.getLogger(PolicyLifecycleJpaService.class);
    private static final int DEFAULT_POLICY_TERM_YEARS = 1;

    private final CustomerJpaRepository customerRepository;
    private final ProductCatalogJpaService productService;
    private final PremiumCalculator premiumCalculator;
    private final QuoteJpaRepository quoteRepository;
    private final PolicyJpaRepository policyRepository;
    private final ObjectProvider<ReferenceTokenGenerator> tokenGeneratorProvider;
    private final Clock clock;

    public PolicyLifecycleJpaService(
            CustomerJpaRepository customerRepository,
            ProductCatalogJpaService productService,
            PremiumCalculator premiumCalculator,
            QuoteJpaRepository quoteRepository,
            PolicyJpaRepository policyRepository,
            ObjectProvider<ReferenceTokenGenerator> tokenGeneratorProvider,
            Clock clock
    ) {
        this.customerRepository = customerRepository;
        this.productService = productService;
        this.premiumCalculator = premiumCalculator;
        this.quoteRepository = quoteRepository;
        this.policyRepository = policyRepository;
        this.tokenGeneratorProvider = tokenGeneratorProvider;
        this.clock = clock;
    }

    @Transactional
    public CustomerResponse registerCustomer(CreateCustomerRequest request) {
        String email = request.email().strip().toLowerCase();
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEntityException("Customer email already registered: " + email);
        }
        String address = request.address() == null ? null : request.address().strip();
        CustomerEntity saved = customerRepository.save(new CustomerEntity(
                request.fullName().strip(),
                email,
                request.phone().strip(),
                address
        ));
        return toCustomerResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> listCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable).map(this::toCustomerResponse);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long customerId) {
        return toCustomerResponse(findCustomerOrThrow(customerId));
    }

    @Transactional
    public CustomerResponse updateCustomer(Long customerId, CreateCustomerRequest request) {
        CustomerEntity customer = findCustomerOrThrow(customerId);
        String email = request.email().strip().toLowerCase();
        if (!customer.getEmail().equalsIgnoreCase(email) && customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEntityException("Customer email already registered: " + email);
        }
        customer.setFullName(request.fullName().strip());
        customer.setEmail(email);
        customer.setPhone(request.phone().strip());
        customer.setAddress(request.address() == null ? null : request.address().strip());
        return toCustomerResponse(customer);
    }

    @Transactional
    public void deleteCustomer(Long customerId) {
        CustomerEntity customer = findCustomerOrThrow(customerId);
        if (policyRepository.existsByCustomer_Id(customerId) || quoteRepository.existsByCustomer_Id(customerId)) {
            throw new BusinessRuleException(
                    "Cannot delete customer " + customerId + " because associated quotes or policies exist");
        }
        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public List<QuoteResponse> listQuotes() {
        return quoteRepository.findAllWithDetails().stream().map(this::toQuoteResponse).toList();
    }

    @Transactional(readOnly = true)
    public QuoteResponse getQuote(String quoteIdOrCode) {
        return toQuoteResponse(findQuoteOrThrow(quoteIdOrCode));
    }

    @Transactional(readOnly = true)
    public List<QuoteResponse> listCustomerQuotes(Long customerId) {
        findCustomerOrThrow(customerId);
        return quoteRepository.findByCustomerIdWithDetails(customerId).stream()
                .map(this::toQuoteResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<PolicyResponse> listCustomerPolicies(Long customerId, Pageable pageable) {
        findCustomerOrThrow(customerId);
        return policyRepository.findByCustomerIdWithDetails(customerId, pageable).map(this::toPolicyResponse);
    }

    @Transactional
    public QuoteResponse generateQuote(CreateQuoteRequest request) {
        CustomerEntity customer = findCustomerOrThrow(request.customerId());
        ProductEntity product = productService.findEntityOrThrow(request.productCode());
        if (!product.isActive()) {
            throw new BusinessRuleException("Cannot generate quote for inactive product: " + product.getProductCode());
        }

        BigDecimal quotedPremium = premiumCalculator.calculatePremium(
                product.getBasePremium(),
                product.getCoverageLimit(),
                request.requestedSumInsured()
        );

        String quoteCode;
        do {
            quoteCode = tokenGeneratorProvider.getObject().nextCode(InsuranceConstants.QUOTE_PREFIX);
        } while (quoteRepository.existsByQuoteCode(quoteCode));
        LocalDateTime validUntil = LocalDateTime.now(clock).plusDays(InsuranceConstants.QUOTE_VALIDITY_DAYS);
        QuoteEntity saved = quoteRepository.save(new QuoteEntity(
                quoteCode,
                customer,
                product,
                request.requestedSumInsured(),
                quotedPremium,
                validUntil
        ));
        return toQuoteResponse(saved);
    }

    @Transactional
    public QuoteResponse acceptQuote(String quoteIdOrCode) {
        QuoteEntity quote = findQuoteOrThrow(quoteIdOrCode);
        if (quote.getStatus() == QuoteStatus.EXPIRED || quote.getValidUntil().isBefore(LocalDateTime.now(clock))) {
            quote.setStatus(QuoteStatus.EXPIRED);
            throw new InvalidClaimStatusTransitionException("Cannot accept expired quote: " + quote.getQuoteCode());
        }
        if (quote.getStatus() != QuoteStatus.GENERATED) {
            throw new InvalidClaimStatusTransitionException(
                    "Only GENERATED quotes can be accepted; current status: " + quote.getStatus());
        }
        quote.setStatus(QuoteStatus.ACCEPTED);
        return toQuoteResponse(quote);
    }

    @Transactional
    public PolicyResponse issuePolicy(IssuePolicyRequest request) {
        return issuePolicyByQuoteIdOrCode(request.quoteCode(), request.startDate());
    }

    @Transactional
    public PolicyResponse issuePolicyByQuoteIdOrCode(String quoteIdOrCode, LocalDate requestedStartDate) {
        QuoteEntity quote = findQuoteOrThrow(quoteIdOrCode);

        if (quote.getStatus() == QuoteStatus.EXPIRED || quote.getValidUntil().isBefore(LocalDateTime.now(clock))) {
            quote.setStatus(QuoteStatus.EXPIRED);
            throw new BusinessRuleException("Cannot issue policy from expired quote: " + quote.getQuoteCode());
        }
        if (quote.getStatus() != QuoteStatus.ACCEPTED) {
            throw new InvalidClaimStatusTransitionException(
                    "Policy can only be issued from an ACCEPTED quote; current status: " + quote.getStatus());
        }
        if (policyRepository.existsByQuote_Id(quote.getId())) {
            throw new DuplicateEntityException("Policy already issued for quote: " + quote.getQuoteCode());
        }

        LocalDate startDate = requestedStartDate != null ? requestedStartDate : LocalDate.now(clock);
        LocalDate endDate = startDate.plusYears(DEFAULT_POLICY_TERM_YEARS);

        String prefix = switch (quote.getProduct().getProductType()) {
            case HEALTH -> "POL-HLT";
            case MOTOR -> "POL-MOT";
            case LIFE -> "POL-LIF";
        };
        String policyNumber;
        do {
            policyNumber = tokenGeneratorProvider.getObject().nextCode(prefix);
        } while (policyRepository.existsByPolicyNumber(policyNumber));

        PolicyEntity policy = new PolicyEntity(
                policyNumber,
                quote,
                quote.getCustomer(),
                quote.getProduct(),
                quote.getSumInsured(),
                quote.getQuotedPremium(),
                startDate,
                endDate
        );
        PolicyEntity saved = policyRepository.save(policy);
        log.info("Issued policy={} from quote={} sumInsured={}",
                saved.getPolicyNumber(), quote.getQuoteCode(), saved.getSumInsured());
        return toPolicyResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<PolicyResponse> listPolicies(Pageable pageable) {
        return policyRepository.findAllWithDetails(pageable).map(this::toPolicyResponse);
    }

    @Transactional(readOnly = true)
    public PolicyResponse getPolicy(String policyIdOrNumber) {
        return toPolicyResponse(findPolicyOrThrow(policyIdOrNumber));
    }

    @Transactional
    public PolicyResponse cancelPolicy(String policyIdOrNumber) {
        PolicyEntity policy = findPolicyOrThrow(policyIdOrNumber);
        if (policy.getStatus() == PolicyStatus.CANCELLED) {
            throw new BusinessRuleException("Policy is already cancelled: " + policy.getPolicyNumber());
        }
        if (policy.getStatus() == PolicyStatus.EXPIRED) {
            throw new BusinessRuleException("Expired policy cannot be cancelled: " + policy.getPolicyNumber());
        }
        policy.setStatus(PolicyStatus.CANCELLED);
        return toPolicyResponse(policy);
    }

    private CustomerEntity findCustomerOrThrow(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new PolicyNotFoundException("Customer not found: " + customerId));
    }

    private QuoteEntity findQuoteOrThrow(String quoteIdOrCode) {
        String key = quoteIdOrCode.strip();
        if (isDigits(key)) {
            return quoteRepository.findByIdWithDetails(Long.parseLong(key))
                    .or(() -> quoteRepository.findByQuoteCodeWithDetails(key))
                    .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteIdOrCode));
        }
        return quoteRepository.findByQuoteCodeWithDetails(key)
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteIdOrCode));
    }

    public PolicyEntity findPolicyOrThrow(String policyIdOrNumber) {
        String key = policyIdOrNumber.strip();
        if (isDigits(key)) {
            return policyRepository.findByIdWithDetails(Long.parseLong(key))
                    .or(() -> policyRepository.findByPolicyNumberWithDetails(key))
                    .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyIdOrNumber));
        }
        return policyRepository.findByPolicyNumberWithDetails(key)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyIdOrNumber));
    }

    private boolean isDigits(String value) {
        return !value.isEmpty() && value.chars().allMatch(Character::isDigit);
    }

    private CustomerResponse toCustomerResponse(CustomerEntity c) {
        return new CustomerResponse(
                c.getId(),
                c.getFullName(),
                c.getEmail(),
                c.getPhone(),
                c.getAddress(),
                c.getCreatedAt()
        );
    }

    private QuoteResponse toQuoteResponse(QuoteEntity q) {
        return new QuoteResponse(
                q.getId(),
                q.getQuoteCode(),
                q.getCustomer().getId(),
                q.getCustomer().getFullName(),
                q.getProduct().getProductCode(),
                q.getProduct().getProductName(),
                q.getSumInsured(),
                q.getQuotedPremium(),
                q.getStatus(),
                q.getCreatedAt(),
                q.getValidUntil()
        );
    }

    private PolicyResponse toPolicyResponse(PolicyEntity p) {
        return new PolicyResponse(
                p.getId(),
                p.getPolicyNumber(),
                p.getQuote().getQuoteCode(),
                p.getCustomer().getId(),
                p.getCustomer().getFullName(),
                p.getProduct().getProductCode(),
                p.getProduct().getProductType(),
                p.getSumInsured(),
                p.getRemainingCoverage(),
                p.getPremiumAmount(),
                p.getStartDate(),
                p.getEndDate(),
                p.getStatus()
        );
    }
}
