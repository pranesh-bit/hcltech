package com.insurance.jpa.service;

import com.insurance.api.dto.CustomerDtos.CreateCustomerRequest;
import com.insurance.api.dto.CustomerDtos.CustomerResponse;
import com.insurance.api.dto.PolicyDtos.*;
import com.insurance.config.InsuranceBeanConfig.ReferenceTokenGenerator;
import com.insurance.constants.InsuranceConstants;
import com.insurance.exception.DuplicateEntityException;
import com.insurance.exception.InvalidClaimStatusTransitionException;
import com.insurance.exception.PolicyNotFoundException;
import com.insurance.jpa.entity.*;
import com.insurance.jpa.repository.*;
import com.insurance.model.InstallmentStatus;
import com.insurance.model.QuoteStatus;
import com.insurance.service.PolicyIssuanceService.InstallmentFrequency;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PolicyLifecycleJpaService {

    private final CustomerJpaRepository customerRepository;
    private final ProductCatalogJpaService productService;
    private final QuoteJpaRepository quoteRepository;
    private final PolicyJpaRepository policyRepository;
    private final PremiumInstallmentJpaRepository installmentRepository;
    private final ObjectProvider<ReferenceTokenGenerator> tokenGeneratorProvider;
    private final Clock clock;

    public PolicyLifecycleJpaService(
            CustomerJpaRepository customerRepository,
            ProductCatalogJpaService productService,
            QuoteJpaRepository quoteRepository,
            PolicyJpaRepository policyRepository,
            PremiumInstallmentJpaRepository installmentRepository,
            ObjectProvider<ReferenceTokenGenerator> tokenGeneratorProvider,
            Clock clock
    ) {
        this.customerRepository = customerRepository;
        this.productService = productService;
        this.quoteRepository = quoteRepository;
        this.policyRepository = policyRepository;
        this.installmentRepository = installmentRepository;
        this.tokenGeneratorProvider = tokenGeneratorProvider;
        this.clock = clock;
    }

    @Transactional
    public CustomerResponse registerCustomer(CreateCustomerRequest request) {
        String email = request.email().strip().toLowerCase();
        String govId = request.governmentId().strip().toUpperCase();
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEntityException("Customer email already registered: " + email);
        }
        if (customerRepository.existsByGovernmentId(govId)) {
            throw new DuplicateEntityException("Government ID already registered: " + govId);
        }
        CustomerEntity saved = customerRepository.save(new CustomerEntity(
                request.fullName().strip(), email, request.phone().strip(), govId, request.city().strip()));
        return toCustomerResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> listCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable).map(this::toCustomerResponse);
    }

    @Transactional(readOnly = true)
    public Page<PolicyResponse> listCustomerPolicies(Long customerId, Pageable pageable) {
        if (!customerRepository.existsById(customerId)) {
            throw new PolicyNotFoundException("Customer not found: " + customerId);
        }
        return policyRepository.findByCustomerIdWithDetails(customerId, pageable).map(this::toPolicyResponse);
    }

    @Transactional
    public QuoteResponse generateQuote(CreateQuoteRequest request) {
        CustomerEntity customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new PolicyNotFoundException("Customer not found: " + request.customerId()));
        ProductEntity product = productService.findEntityOrThrow(request.productCode());
        if (!product.isActive()) {
            throw new InvalidClaimStatusTransitionException("Cannot generate quote for inactive product: " + product.getProductCode());
        }

        BigDecimal gstFactor = BigDecimal.ONE.add(BigDecimal.valueOf(InsuranceConstants.GST_TAX_RATE));
        BigDecimal totalQuoted = product.getBasePremium().multiply(gstFactor).setScale(2, RoundingMode.HALF_UP);

        String quoteCode = tokenGeneratorProvider.getObject().nextCode(InsuranceConstants.QUOTE_PREFIX);
        LocalDateTime validUntil = LocalDateTime.now(clock).plusDays(InsuranceConstants.QUOTE_VALIDITY_DAYS);
        QuoteEntity saved = quoteRepository.save(new QuoteEntity(quoteCode, customer, product, totalQuoted, validUntil));
        return toQuoteResponse(saved);
    }

    @Transactional
    public QuoteResponse acceptQuote(String quoteCode) {
        QuoteEntity quote = quoteRepository.findByQuoteCodeWithDetails(quoteCode.strip())
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteCode));
        if (quote.getValidUntil().isBefore(LocalDateTime.now(clock))) {
            quote.setStatus(QuoteStatus.EXPIRED);
            throw new InvalidClaimStatusTransitionException("Cannot accept expired quote: " + quoteCode);
        }
        if (quote.getStatus() != QuoteStatus.GENERATED) {
            throw new InvalidClaimStatusTransitionException("Only GENERATED quotes can be accepted; current status: " + quote.getStatus());
        }
        quote.setStatus(QuoteStatus.ACCEPTED);
        return toQuoteResponse(quote);
    }

    @Transactional
    public PolicyResponse issuePolicy(IssuePolicyRequest request) {
        String quoteCode = request.quoteCode().strip();
        QuoteEntity quote = quoteRepository.findByQuoteCodeWithDetails(quoteCode)
                .orElseThrow(() -> new PolicyNotFoundException("Quote not found: " + quoteCode));

        if (quote.getStatus() != QuoteStatus.ACCEPTED) {
            throw new InvalidClaimStatusTransitionException(
                    "Policy can only be issued from an ACCEPTED quote; current status: " + quote.getStatus());
        }
        if (policyRepository.existsByQuote_QuoteCode(quoteCode)) {
            throw new DuplicateEntityException("Policy already issued for quote: " + quoteCode);
        }

        String prefix = switch (quote.getProduct().getProductType()) {
            case HEALTH -> "POL-HLT";
            case MOTOR -> "POL-MOT";
            case LIFE -> "POL-LIF";
        };
        String policyNumber = tokenGeneratorProvider.getObject().nextCode(prefix);
        LocalDate endDate = request.startDate().plusYears(request.termYears());

        PolicyEntity policy = new PolicyEntity(
                policyNumber,
                quote,
                quote.getCustomer(),
                quote.getProduct(),
                quote.getProduct().getCoverageLimit(),
                quote.getQuotedPremium(),
                request.startDate(),
                endDate
        );
        PolicyEntity savedPolicy = policyRepository.save(policy);
        createInstallments(savedPolicy, request.frequency());
        return toPolicyResponse(savedPolicy);
    }

    @Transactional(readOnly = true)
    public PolicyResponse getPolicy(String policyNumber) {
        PolicyEntity policy = policyRepository.findByPolicyNumberWithDetails(policyNumber.strip())
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyNumber));
        return toPolicyResponse(policy);
    }

    @Transactional(readOnly = true)
    public List<InstallmentResponse> getInstallments(String policyNumber) {
        if (policyRepository.findByPolicyNumber(policyNumber.strip()).isEmpty()) {
            throw new PolicyNotFoundException("Policy not found: " + policyNumber);
        }
        return installmentRepository.findByPolicy_PolicyNumberOrderByInstallmentNumberAsc(policyNumber.strip())
                .stream()
                .map(this::toInstallmentResponse)
                .toList();
    }

    @Transactional
    public InstallmentResponse payInstallment(String policyNumber, int installmentNumber) {
        PremiumInstallmentEntity installment = installmentRepository
                .findByPolicy_PolicyNumberAndInstallmentNumber(policyNumber.strip(), installmentNumber)
                .orElseThrow(() -> new PolicyNotFoundException(
                        "Installment #" + installmentNumber + " not found for policy: " + policyNumber));
        if (installment.getStatus() == InstallmentStatus.PAID) {
            throw new DuplicateEntityException("Installment #" + installmentNumber + " is already paid");
        }
        installment.setStatus(InstallmentStatus.PAID);
        installment.setPaymentReference(tokenGeneratorProvider.getObject().nextCode("PAY"));
        installment.setPaidAt(LocalDateTime.now(clock));
        return toInstallmentResponse(installment);
    }

    private void createInstallments(PolicyEntity policy, InstallmentFrequency frequency) {
        int count = frequency.getCount();
        int stepMonths = 12 / count;
        BigDecimal perInstallment = policy.getPremiumAmount()
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);

        for (int i = 1; i <= count; i++) {
            BigDecimal amount = (i == count)
                    ? policy.getPremiumAmount().subtract(perInstallment.multiply(BigDecimal.valueOf(count - 1)))
                    : perInstallment;
            LocalDate dueDate = policy.getStartDate().plusMonths((long) (i - 1) * stepMonths);
            PremiumInstallmentEntity inst = new PremiumInstallmentEntity(policy, i, dueDate, amount);
            if (i == 1) {
                inst.setStatus(InstallmentStatus.PAID);
                inst.setPaymentReference(tokenGeneratorProvider.getObject().nextCode("PAY-INIT"));
                inst.setPaidAt(LocalDateTime.now(clock));
            }
            installmentRepository.save(inst);
        }
    }

    private CustomerResponse toCustomerResponse(CustomerEntity c) {
        String email = c.getEmail();
        int atIdx = email.indexOf('@');
        String masked = (atIdx <= 1) ? "***" : email.charAt(0) + "***" + email.substring(atIdx);
        return new CustomerResponse(c.getId(), c.getFullName(), masked, c.getCity());
    }

    private QuoteResponse toQuoteResponse(QuoteEntity q) {
        return new QuoteResponse(
                q.getId(),
                q.getQuoteCode(),
                q.getCustomer().getId(),
                q.getCustomer().getFullName(),
                q.getProduct().getProductCode(),
                q.getProduct().getProductName(),
                q.getQuotedPremium(),
                q.getStatus(),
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

    private InstallmentResponse toInstallmentResponse(PremiumInstallmentEntity i) {
        return new InstallmentResponse(
                i.getId(),
                i.getPolicy().getPolicyNumber(),
                i.getInstallmentNumber(),
                i.getDueDate(),
                i.getAmount(),
                i.getStatus(),
                i.getPaymentReference(),
                i.getPaidAt()
        );
    }
}
