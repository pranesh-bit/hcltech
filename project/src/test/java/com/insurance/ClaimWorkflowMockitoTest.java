package com.insurance;

import com.insurance.api.dto.ClaimDtos.ApproveClaimRequest;
import com.insurance.api.dto.ClaimDtos.ClaimResponse;
import com.insurance.api.dto.ClaimDtos.RejectClaimRequest;
import com.insurance.api.dto.ClaimDtos.SettlementResponse;
import com.insurance.api.dto.ClaimDtos.SubmitClaimRequest;
import com.insurance.config.InsuranceBeanConfig.ReferenceTokenGenerator;
import com.insurance.exception.BusinessRuleException;
import com.insurance.exception.CoverageLimitExceededException;
import com.insurance.exception.DuplicateEntityException;
import com.insurance.exception.InvalidClaimStatusTransitionException;
import com.insurance.jpa.entity.*;
import com.insurance.jpa.repository.ClaimJpaRepository;
import com.insurance.jpa.repository.PolicyJpaRepository;
import com.insurance.jpa.repository.SettlementJpaRepository;
import com.insurance.jpa.service.ClaimWorkflowJpaService;
import com.insurance.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Day 32 — Mockito verification of claim settlement transitions and ArgumentCaptor inspection.
 */
@ExtendWith(MockitoExtension.class)
class ClaimWorkflowMockitoTest {

    @Mock
    private PolicyJpaRepository policyRepository;
    @Mock
    private ClaimJpaRepository claimRepository;
    @Mock
    private SettlementJpaRepository settlementRepository;
    @Mock
    private ObjectProvider<ReferenceTokenGenerator> tokenProvider;

    @Captor
    private ArgumentCaptor<ClaimEntity> claimCaptor;
    @Captor
    private ArgumentCaptor<SettlementEntity> settlementCaptor;

    private ClaimWorkflowJpaService claimService;

    @BeforeEach
    void setUp() {
        claimService = new ClaimWorkflowJpaService(
                policyRepository, claimRepository, settlementRepository, tokenProvider);
    }

    @Test
    void settleClaimRequiresApprovedStatusAndPersistsCompletedSettlement() {
        CustomerEntity customer = new CustomerEntity("Priya", "priya@example.com", "9845011223", "Kochi");
        ProductEntity product = new ProductEntity("HLT-STD-500", "Health", ProductType.HEALTH,
                "Desc", new BigDecimal("500000"), new BigDecimal("10000"));
        QuoteEntity quote = new QuoteEntity("QUO-1", customer, product,
                new BigDecimal("250000"), new BigDecimal("5000"), LocalDateTime.now().plusDays(10));
        PolicyEntity policy = new PolicyEntity("POL-HLT-5001", quote, customer, product,
                new BigDecimal("250000"), new BigDecimal("5000"),
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 12, 1));
        ClaimEntity claim = new ClaimEntity("CLM-5001", policy, new BigDecimal("50000"),
                "Surgery", LocalDate.of(2026, 12, 10), ClaimPriority.HIGH);

        when(claimRepository.findByClaimNumberWithPolicy("CLM-5001")).thenReturn(Optional.of(claim));

        // SUBMITTED claim cannot be settled -> settlementRepository.save() never called
        assertThrows(InvalidClaimStatusTransitionException.class, () -> claimService.settleClaim("CLM-5001"));
        verify(settlementRepository, never()).save(any());

        // Move claim to APPROVED and settle
        claim.setStatus(ClaimStatus.APPROVED);
        claim.setApprovedAmount(new BigDecimal("42000.00"));
        when(settlementRepository.existsByClaim_Id(claim.getId())).thenReturn(false);
        when(tokenProvider.getObject()).thenReturn(new ReferenceTokenGenerator());
        when(settlementRepository.existsByPaymentReference(any())).thenReturn(false);
        when(settlementRepository.save(any(SettlementEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        SettlementResponse settled = claimService.settleClaim("CLM-5001");

        verify(settlementRepository).save(settlementCaptor.capture());
        assertEquals(SettlementStatus.COMPLETED, settlementCaptor.getValue().getStatus());
        assertEquals(0, new BigDecimal("42000.00").compareTo(settled.amountPaid()));
        assertEquals(ClaimStatus.SETTLED, claim.getStatus());
    }

    @Test
    void submitClaimSucceedsWithinActivePeriodAndRemainingCoverage() throws CoverageLimitExceededException {
        PolicyEntity policy = createActivePolicy();
        when(policyRepository.findByPolicyNumberWithDetails("POL-HLT-5001")).thenReturn(Optional.of(policy));
        when(claimRepository.sumApprovedAmountsByPolicyId(policy.getId(),
                java.util.List.of(ClaimStatus.APPROVED, ClaimStatus.SETTLED))).thenReturn(new BigDecimal("50000.00"));
        when(tokenProvider.getObject()).thenReturn(new ReferenceTokenGenerator());
        when(claimRepository.existsByClaimNumber(any())).thenReturn(false);
        when(claimRepository.save(any(ClaimEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ClaimResponse response = claimService.submitClaim(new SubmitClaimRequest(
                "POL-HLT-5001", new BigDecimal("75000.00"), "  Fracture care  ",
                LocalDate.of(2026, 12, 15), ClaimPriority.URGENT));

        verify(claimRepository).save(claimCaptor.capture());
        assertEquals(ClaimStatus.SUBMITTED, claimCaptor.getValue().getStatus());
        assertEquals("Fracture care", claimCaptor.getValue().getDescription());
        assertEquals(ClaimPriority.URGENT, response.priority());
    }

    @Test
    void submitClaimRejectsCancelledPolicyWithoutSaving() {
        PolicyEntity policy = createActivePolicy();
        policy.setStatus(PolicyStatus.CANCELLED);
        when(policyRepository.findByPolicyNumberWithDetails("POL-HLT-5001")).thenReturn(Optional.of(policy));

        assertThrows(BusinessRuleException.class, () -> claimService.submitClaim(new SubmitClaimRequest(
                "POL-HLT-5001", new BigDecimal("10000.00"), "Consult",
                LocalDate.of(2026, 12, 10), ClaimPriority.NORMAL)));

        verify(claimRepository, never()).save(any());
    }

    @Test
    void submitClaimRejectsIncidentOutsidePolicyPeriod() {
        PolicyEntity policy = createActivePolicy();
        when(policyRepository.findByPolicyNumberWithDetails("POL-HLT-5001")).thenReturn(Optional.of(policy));

        assertThrows(BusinessRuleException.class, () -> claimService.submitClaim(new SubmitClaimRequest(
                "POL-HLT-5001", new BigDecimal("10000.00"), "Out of term",
                LocalDate.of(2026, 11, 20), ClaimPriority.NORMAL)));

        verify(claimRepository, never()).save(any());
    }

    @Test
    void submitClaimRejectsAmountExceedingRemainingCoverage() {
        PolicyEntity policy = createActivePolicy();
        when(policyRepository.findByPolicyNumberWithDetails("POL-HLT-5001")).thenReturn(Optional.of(policy));
        when(claimRepository.sumApprovedAmountsByPolicyId(policy.getId(),
                java.util.List.of(ClaimStatus.APPROVED, ClaimStatus.SETTLED))).thenReturn(new BigDecimal("220000.00"));

        assertThrows(CoverageLimitExceededException.class, () -> claimService.submitClaim(new SubmitClaimRequest(
                "POL-HLT-5001", new BigDecimal("50000.00"), "Exceeds 30k remaining",
                LocalDate.of(2026, 12, 10), ClaimPriority.HIGH)));

        verify(claimRepository, never()).save(any());
    }

    @Test
    void reviewApproveAndRejectTransitionsUpdateClaimAndCoverageProperly() throws CoverageLimitExceededException {
        PolicyEntity policy = createActivePolicy();
        ClaimEntity claim = new ClaimEntity("CLM-7001", policy, new BigDecimal("60000.00"),
                "Diagnostic", LocalDate.of(2026, 12, 10), ClaimPriority.NORMAL);

        when(claimRepository.findByClaimNumberWithPolicy("CLM-7001")).thenReturn(Optional.of(claim));
        when(claimRepository.sumApprovedAmountsByPolicyId(policy.getId(),
                java.util.List.of(ClaimStatus.APPROVED, ClaimStatus.SETTLED))).thenReturn(BigDecimal.ZERO);

        ClaimResponse underReview = claimService.moveToUnderReview("CLM-7001");
        assertEquals(ClaimStatus.UNDER_REVIEW, underReview.status());

        ClaimResponse approved = claimService.approveClaim("CLM-7001",
                new ApproveClaimRequest(new BigDecimal("45000.00"), "Approved after audit"));
        assertEquals(ClaimStatus.APPROVED, approved.status());
        assertEquals(0, new BigDecimal("205000.00").compareTo(policy.getRemainingCoverage()));

        ClaimEntity rejectedCandidate = new ClaimEntity("CLM-7002", policy, new BigDecimal("20000.00"),
                "Routine dental", LocalDate.of(2026, 12, 11), ClaimPriority.LOW);
        when(claimRepository.findByClaimNumberWithPolicy("CLM-7002")).thenReturn(Optional.of(rejectedCandidate));

        ClaimResponse rejected = claimService.rejectClaim("CLM-7002",
                new RejectClaimRequest("Excluded under policy"));
        assertEquals(ClaimStatus.REJECTED, rejected.status());
        assertEquals(0, BigDecimal.ZERO.compareTo(rejected.approvedAmount()));
    }

    @Test
    void approveClaimRejectsInvalidStateAndAmountExceedingRequested() {
        PolicyEntity policy = createActivePolicy();
        ClaimEntity submitted = new ClaimEntity("CLM-8001", policy, new BigDecimal("30000.00"),
                "Care", LocalDate.of(2026, 12, 10), ClaimPriority.NORMAL);
        when(claimRepository.findByClaimNumberWithPolicy("CLM-8001")).thenReturn(Optional.of(submitted));

        assertThrows(InvalidClaimStatusTransitionException.class, () -> claimService.approveClaim("CLM-8001",
                new ApproveClaimRequest(new BigDecimal("20000.00"), "Not reviewed yet")));

        submitted.setStatus(ClaimStatus.UNDER_REVIEW);
        assertThrows(IllegalArgumentException.class, () -> claimService.approveClaim("CLM-8001",
                new ApproveClaimRequest(new BigDecimal("40000.00"), "Exceeds requested")));
    }

    @Test
    void settleClaimRejectsAlreadySettledClaimWithoutSaving() {
        PolicyEntity policy = createActivePolicy();
        ClaimEntity settledClaim = new ClaimEntity("CLM-9001", policy, new BigDecimal("30000.00"),
                "Care", LocalDate.of(2026, 12, 10), ClaimPriority.NORMAL);
        settledClaim.setStatus(ClaimStatus.SETTLED);
        when(claimRepository.findByClaimNumberWithPolicy("CLM-9001")).thenReturn(Optional.of(settledClaim));

        assertThrows(DuplicateEntityException.class, () -> claimService.settleClaim("CLM-9001"));
        verify(settlementRepository, never()).save(any());
    }

    @ParameterizedTest(name = "Success incident date within 2026-12-01..2027-12-01 -> {0}")
    @ValueSource(strings = {"2026-12-01", "2027-06-15", "2027-12-01"})
    void submitClaimSucceedsOnInclusivePolicyDateBoundaries(String incidentDateText)
            throws CoverageLimitExceededException {
        PolicyEntity policy = createActivePolicy();
        LocalDate incidentDate = LocalDate.parse(incidentDateText);
        when(policyRepository.findByPolicyNumberWithDetails("POL-HLT-5001")).thenReturn(Optional.of(policy));
        when(claimRepository.sumApprovedAmountsByPolicyId(policy.getId(),
                java.util.List.of(ClaimStatus.APPROVED, ClaimStatus.SETTLED))).thenReturn(BigDecimal.ZERO);
        when(tokenProvider.getObject()).thenReturn(new ReferenceTokenGenerator());
        when(claimRepository.existsByClaimNumber(any())).thenReturn(false);
        when(claimRepository.save(any(ClaimEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ClaimResponse response = claimService.submitClaim(new SubmitClaimRequest(
                "POL-HLT-5001", new BigDecimal("25000.00"), "Valid date claim",
                incidentDate, ClaimPriority.NORMAL));

        assertEquals(ClaimStatus.SUBMITTED, response.status());
        assertEquals(incidentDate, response.incidentDate());
        verify(claimRepository).save(any(ClaimEntity.class));
    }

    @ParameterizedTest(name = "Failure incident date outside 2026-12-01..2027-12-01 -> {0}")
    @NullSource
    @ValueSource(strings = {"2026-11-30", "2025-12-01", "2027-12-02", "2028-12-01"})
    void submitClaimRejectsOutOfRangeOrNullIncidentDates(String incidentDateText) {
        PolicyEntity policy = createActivePolicy();
        LocalDate incidentDate = incidentDateText == null ? null : LocalDate.parse(incidentDateText);
        when(policyRepository.findByPolicyNumberWithDetails("POL-HLT-5001")).thenReturn(Optional.of(policy));

        assertThrows(BusinessRuleException.class, () -> claimService.submitClaim(new SubmitClaimRequest(
                "POL-HLT-5001", new BigDecimal("25000.00"), "Out of period date",
                incidentDate, ClaimPriority.NORMAL)));

        verify(claimRepository, never()).save(any());
    }

    private PolicyEntity createActivePolicy() {
        CustomerEntity customer = new CustomerEntity("Priya", "priya@example.com", "9845011223", "Kochi");
        ProductEntity product = new ProductEntity("HLT-STD-500", "Health", ProductType.HEALTH,
                "Desc", new BigDecimal("500000"), new BigDecimal("10000"));
        QuoteEntity quote = new QuoteEntity("QUO-1", customer, product,
                new BigDecimal("250000"), new BigDecimal("5000"), LocalDateTime.now().plusDays(10));
        return new PolicyEntity("POL-HLT-5001", quote, customer, product,
                new BigDecimal("250000"), new BigDecimal("5000"),
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 12, 1));
    }
}
