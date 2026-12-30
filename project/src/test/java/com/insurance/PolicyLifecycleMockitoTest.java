package com.insurance;

import com.insurance.api.dto.CustomerDtos.CreateCustomerRequest;
import com.insurance.api.dto.CustomerDtos.CustomerResponse;
import com.insurance.api.dto.PolicyDtos.CreateQuoteRequest;
import com.insurance.api.dto.PolicyDtos.PolicyResponse;
import com.insurance.api.dto.PolicyDtos.QuoteResponse;
import com.insurance.config.InsuranceBeanConfig.ReferenceTokenGenerator;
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
import com.insurance.jpa.service.PolicyLifecycleJpaService;
import com.insurance.jpa.service.PremiumCalculator;
import com.insurance.jpa.service.ProductCatalogJpaService;
import com.insurance.model.PolicyStatus;
import com.insurance.model.ProductType;
import com.insurance.model.QuoteStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Day 32 — Mockito unit tests using stubbing, verify(), never(), and ArgumentCaptor.
 */
@ExtendWith(MockitoExtension.class)
class PolicyLifecycleMockitoTest {

    @Mock
    private CustomerJpaRepository customerRepository;
    @Mock
    private ProductCatalogJpaService productService;
    @Mock
    private QuoteJpaRepository quoteRepository;
    @Mock
    private PolicyJpaRepository policyRepository;
    @Mock
    private ObjectProvider<ReferenceTokenGenerator> tokenProvider;

    @Captor
    private ArgumentCaptor<CustomerEntity> customerCaptor;
    @Captor
    private ArgumentCaptor<QuoteEntity> quoteCaptor;
    @Captor
    private ArgumentCaptor<PolicyEntity> policyCaptor;

    private PolicyLifecycleJpaService service;
    private Clock fixedClock;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-12-22T10:00:00Z"), ZoneOffset.UTC);
        service = new PolicyLifecycleJpaService(
                customerRepository,
                productService,
                new PremiumCalculator(),
                quoteRepository,
                policyRepository,
                tokenProvider,
                fixedClock
        );
    }

    @Test
    void generateQuoteCapturesCalculatedPremiumAndThirtyDayValidity() {
        CustomerEntity customer = new CustomerEntity("Aarav", "aarav@example.com", "9876543210", "Chennai");
        ProductEntity product = new ProductEntity("HLT-STD-500", "Health Standard", ProductType.HEALTH,
                "Desc", new BigDecimal("500000.00"), new BigDecimal("10000.00"));

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productService.findEntityOrThrow("HLT-STD-500")).thenReturn(product);
        when(tokenProvider.getObject()).thenReturn(new ReferenceTokenGenerator());
        when(quoteRepository.existsByQuoteCode(any())).thenReturn(false);
        when(quoteRepository.save(any(QuoteEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        QuoteResponse response = service.generateQuote(
                new CreateQuoteRequest(1L, "HLT-STD-500", new BigDecimal("250000.00")));

        verify(quoteRepository, times(1)).save(quoteCaptor.capture());
        QuoteEntity saved = quoteCaptor.getValue();
        assertEquals(0, new BigDecimal("5000.00").compareTo(saved.getQuotedPremium()));
        assertEquals(LocalDateTime.of(2027, 1, 21, 10, 0), saved.getValidUntil());
        assertEquals(QuoteStatus.GENERATED, response.status());
    }

    @Test
    void inactiveProductRejectsQuoteWithoutSaving() {
        CustomerEntity customer = new CustomerEntity("Aarav", "aarav@example.com", "9876543210", "Chennai");
        ProductEntity inactive = new ProductEntity("OLD-1", "Legacy", ProductType.MOTOR,
                "Desc", new BigDecimal("100000.00"), new BigDecimal("2000.00"));
        inactive.setActive(false);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productService.findEntityOrThrow("OLD-1")).thenReturn(inactive);

        assertThrows(BusinessRuleException.class, () ->
                service.generateQuote(new CreateQuoteRequest(1L, "OLD-1", new BigDecimal("50000.00"))));

        verify(quoteRepository, never()).save(any());
    }

    @Test
    void issuePolicyCopiesQuoteValuesAndPreventsDuplicatePolicy() {
        CustomerEntity customer = new CustomerEntity("Aarav", "aarav@example.com", "9876543210", "Chennai");
        ProductEntity product = new ProductEntity("HLT-STD-500", "Health Standard", ProductType.HEALTH,
                "Desc", new BigDecimal("500000.00"), new BigDecimal("10000.00"));
        QuoteEntity acceptedQuote = new QuoteEntity(
                "QUO-2001", customer, product,
                new BigDecimal("250000.00"), new BigDecimal("5000.00"),
                LocalDateTime.of(2027, 1, 20, 10, 0));
        acceptedQuote.setStatus(QuoteStatus.ACCEPTED);

        when(quoteRepository.findByQuoteCodeWithDetails("QUO-2001")).thenReturn(Optional.of(acceptedQuote));
        when(policyRepository.existsByQuote_Id(acceptedQuote.getId())).thenReturn(false);
        when(tokenProvider.getObject()).thenReturn(new ReferenceTokenGenerator());
        when(policyRepository.existsByPolicyNumber(any())).thenReturn(false);
        when(policyRepository.save(any(PolicyEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        PolicyResponse issued = service.issuePolicyByQuoteIdOrCode("QUO-2001", LocalDate.of(2026, 12, 22));

        verify(policyRepository).save(policyCaptor.capture());
        assertEquals(0, new BigDecimal("250000.00").compareTo(policyCaptor.getValue().getSumInsured()));
        assertEquals(LocalDate.of(2027, 12, 22), issued.endDate());

        // Duplicate attempt never saves
        when(policyRepository.existsByQuote_Id(acceptedQuote.getId())).thenReturn(true);
        assertThrows(DuplicateEntityException.class,
                () -> service.issuePolicyByQuoteIdOrCode("QUO-2001", null));
        verify(policyRepository, times(1)).save(any());
    }

    @Test
    void registerCustomerNormalizesEmailAndSavesSuccessfully() {
        CreateCustomerRequest request = new CreateCustomerRequest(
                "  Diya Nair  ", "  DIYA.NAIR@Example.COM ", " 9876501234 ", "  Kochi  ");
        when(customerRepository.existsByEmailIgnoreCase("diya.nair@example.com")).thenReturn(false);
        when(customerRepository.save(any(CustomerEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        CustomerResponse response = service.registerCustomer(request);

        verify(customerRepository).save(customerCaptor.capture());
        assertEquals("diya.nair@example.com", customerCaptor.getValue().getEmail());
        assertEquals("Diya Nair", response.fullName());
    }

    @Test
    void registerCustomerRejectsDuplicateEmailWithoutSaving() {
        CreateCustomerRequest request = new CreateCustomerRequest(
                "Diya Nair", "diya@example.com", "9876501234", "Kochi");
        when(customerRepository.existsByEmailIgnoreCase("diya@example.com")).thenReturn(true);

        assertThrows(DuplicateEntityException.class, () -> service.registerCustomer(request));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void acceptQuoteTransitionsGeneratedQuoteToAccepted() {
        CustomerEntity customer = new CustomerEntity("Aarav", "aarav@example.com", "9876543210", "Chennai");
        ProductEntity product = new ProductEntity("HLT-STD-500", "Health", ProductType.HEALTH,
                "Desc", new BigDecimal("500000.00"), new BigDecimal("10000.00"));
        QuoteEntity quote = new QuoteEntity("QUO-3001", customer, product,
                new BigDecimal("250000.00"), new BigDecimal("5000.00"),
                LocalDateTime.of(2027, 1, 20, 10, 0));

        when(quoteRepository.findByQuoteCodeWithDetails("QUO-3001")).thenReturn(Optional.of(quote));

        QuoteResponse accepted = service.acceptQuote("QUO-3001");
        assertEquals(QuoteStatus.ACCEPTED, accepted.status());
    }

    @Test
    void acceptQuoteRejectsExpiredQuoteAndMarksStatusExpired() {
        CustomerEntity customer = new CustomerEntity("Aarav", "aarav@example.com", "9876543210", "Chennai");
        ProductEntity product = new ProductEntity("HLT-STD-500", "Health", ProductType.HEALTH,
                "Desc", new BigDecimal("500000.00"), new BigDecimal("10000.00"));
        QuoteEntity expiredQuote = new QuoteEntity("QUO-OLD", customer, product,
                new BigDecimal("250000.00"), new BigDecimal("5000.00"),
                LocalDateTime.of(2026, 12, 1, 10, 0));

        when(quoteRepository.findByQuoteCodeWithDetails("QUO-OLD")).thenReturn(Optional.of(expiredQuote));

        assertThrows(InvalidClaimStatusTransitionException.class, () -> service.acceptQuote("QUO-OLD"));
        assertEquals(QuoteStatus.EXPIRED, expiredQuote.getStatus());
    }

    @Test
    void issuePolicyRejectsUnacceptedQuoteWithoutSaving() {
        CustomerEntity customer = new CustomerEntity("Aarav", "aarav@example.com", "9876543210", "Chennai");
        ProductEntity product = new ProductEntity("HLT-STD-500", "Health", ProductType.HEALTH,
                "Desc", new BigDecimal("500000.00"), new BigDecimal("10000.00"));
        QuoteEntity generatedOnly = new QuoteEntity("QUO-GEN", customer, product,
                new BigDecimal("250000.00"), new BigDecimal("5000.00"),
                LocalDateTime.of(2027, 1, 20, 10, 0));

        when(quoteRepository.findByQuoteCodeWithDetails("QUO-GEN")).thenReturn(Optional.of(generatedOnly));

        assertThrows(InvalidClaimStatusTransitionException.class,
                () -> service.issuePolicyByQuoteIdOrCode("QUO-GEN", LocalDate.of(2026, 12, 22)));
        verify(policyRepository, never()).save(any());
    }

    @Test
    void cancelPolicyTransitionsActiveToCancelledAndBlocksDuplicateCancel() {
        CustomerEntity customer = new CustomerEntity("Aarav", "aarav@example.com", "9876543210", "Chennai");
        ProductEntity product = new ProductEntity("HLT-STD-500", "Health", ProductType.HEALTH,
                "Desc", new BigDecimal("500000.00"), new BigDecimal("10000.00"));
        QuoteEntity quote = new QuoteEntity("QUO-4001", customer, product,
                new BigDecimal("250000.00"), new BigDecimal("5000.00"),
                LocalDateTime.of(2027, 1, 20, 10, 0));
        PolicyEntity policy = new PolicyEntity("POL-HLT-4001", quote, customer, product,
                new BigDecimal("250000.00"), new BigDecimal("5000.00"),
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 12, 1));

        when(policyRepository.findByPolicyNumberWithDetails("POL-HLT-4001")).thenReturn(Optional.of(policy));

        PolicyResponse cancelled = service.cancelPolicy("POL-HLT-4001");
        assertEquals(PolicyStatus.CANCELLED, cancelled.status());

        assertThrows(BusinessRuleException.class, () -> service.cancelPolicy("POL-HLT-4001"));
    }

    @Test
    void deleteCustomerWithDependentPoliciesThrowsBusinessRuleWithoutDeleting() {
        CustomerEntity customer = new CustomerEntity("Aarav", "aarav@example.com", "9876543210", "Chennai");
        when(customerRepository.findById(10L)).thenReturn(Optional.of(customer));
        when(policyRepository.existsByCustomer_Id(10L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.deleteCustomer(10L));
        verify(customerRepository, never()).delete(any());
    }

    @Test
    void missingCustomerThrowsPolicyNotFoundException() {
        when(customerRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(PolicyNotFoundException.class, () -> service.getCustomer(404L));
    }
}
