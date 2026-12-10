package com.insurance.jpa.service;

import com.insurance.api.dto.ClaimDtos.*;
import com.insurance.config.InsuranceBeanConfig.ReferenceTokenGenerator;
import com.insurance.constants.InsuranceConstants;
import com.insurance.exception.*;
import com.insurance.jpa.entity.ClaimEntity;
import com.insurance.jpa.entity.PolicyEntity;
import com.insurance.jpa.entity.SettlementEntity;
import com.insurance.jpa.repository.ClaimJpaRepository;
import com.insurance.jpa.repository.PolicyJpaRepository;
import com.insurance.jpa.repository.SettlementJpaRepository;
import com.insurance.model.ClaimStatus;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ClaimWorkflowJpaService {

    private final PolicyJpaRepository policyRepository;
    private final ClaimJpaRepository claimRepository;
    private final SettlementJpaRepository settlementRepository;
    private final ObjectProvider<ReferenceTokenGenerator> tokenGeneratorProvider;

    public ClaimWorkflowJpaService(
            PolicyJpaRepository policyRepository,
            ClaimJpaRepository claimRepository,
            SettlementJpaRepository settlementRepository,
            ObjectProvider<ReferenceTokenGenerator> tokenGeneratorProvider
    ) {
        this.policyRepository = policyRepository;
        this.claimRepository = claimRepository;
        this.settlementRepository = settlementRepository;
        this.tokenGeneratorProvider = tokenGeneratorProvider;
    }

    @Transactional(rollbackFor = Exception.class)
    public ClaimResponse submitClaim(SubmitClaimRequest request) throws CoverageLimitExceededException {
        PolicyEntity policy = policyRepository.findByPolicyNumberWithDetails(request.policyNumber().strip())
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + request.policyNumber()));

        if (request.claimAmount().doubleValue() < InsuranceConstants.MINIMUM_CLAIM_AMOUNT) {
            throw new IllegalArgumentException(String.format(
                    "Claim amount must be at least INR %.2f", InsuranceConstants.MINIMUM_CLAIM_AMOUNT));
        }

        if (!policy.isActiveOn(request.incidentDate())) {
            throw new InvalidClaimStatusTransitionException(String.format(
                    "Policy %s is not ACTIVE on incident date %s", policy.getPolicyNumber(), request.incidentDate()));
        }

        if (request.claimAmount().compareTo(policy.getRemainingCoverage()) > 0) {
            throw new CoverageLimitExceededException(
                    String.format("Requested claim INR %s exceeds remaining coverage INR %s for policy %s",
                            request.claimAmount(), policy.getRemainingCoverage(), policy.getPolicyNumber()),
                    policy.getPolicyNumber(),
                    request.claimAmount().doubleValue(),
                    policy.getRemainingCoverage().doubleValue()
            );
        }

        String claimNumber = tokenGeneratorProvider.getObject().nextCode(InsuranceConstants.CLAIM_PREFIX);
        ClaimEntity claim = new ClaimEntity(
                claimNumber,
                policy,
                request.claimAmount(),
                request.description().strip(),
                request.incidentDate(),
                request.priority()
        );
        return toClaimResponse(claimRepository.save(claim));
    }

    @Transactional(readOnly = true)
    public Page<ClaimResponse> listClaims(ClaimStatus status, Pageable pageable) {
        Page<ClaimEntity> page = (status == null)
                ? claimRepository.findAllWithDetails(pageable)
                : claimRepository.findByStatusWithDetails(status, pageable);
        return page.map(this::toClaimResponse);
    }

    @Transactional(readOnly = true)
    public ClaimResponse getClaim(String claimNumber) {
        return toClaimResponse(findClaimOrThrow(claimNumber));
    }

    @Transactional
    public ClaimResponse transitionStage(String claimNumber, ClaimStageRequest request) {
        ClaimEntity claim = findClaimOrThrow(claimNumber);
        ClaimStatus current = claim.getStatus();
        ClaimStatus target = request.targetStatus();
        if (!current.canTransitionTo(target)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Illegal claim transition from %s to %s for %s", current, target, claimNumber),
                    current,
                    target
            );
        }
        claim.setStatus(target);
        if (request.remarks() != null && !request.remarks().isBlank()) {
            claim.setDecisionReason(request.remarks().strip());
        }
        return toClaimResponse(claim);
    }

    @Transactional(rollbackFor = Exception.class)
    public ClaimResponse approveClaim(String claimNumber, ClaimDecisionRequest request)
            throws CoverageLimitExceededException {
        ClaimEntity claim = findClaimOrThrow(claimNumber);
        if (request.approvedAmount() == null || request.approvedAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Approved amount must be positive");
        }
        if (request.approvedAmount().compareTo(claim.getClaimAmount()) > 0) {
            throw new IllegalArgumentException("Approved amount cannot exceed claimed amount");
        }

        ClaimStatus target = request.approvedAmount().compareTo(claim.getClaimAmount()) == 0
                ? ClaimStatus.APPROVED
                : ClaimStatus.PARTIALLY_APPROVED;
        if (!claim.getStatus().canTransitionTo(target)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Claim %s must be at PENDING_DECISION before approval; current status: %s",
                            claimNumber, claim.getStatus()),
                    claim.getStatus(),
                    target
            );
        }

        PolicyEntity policy = claim.getPolicy();
        if (request.approvedAmount().compareTo(policy.getRemainingCoverage()) > 0) {
            throw new CoverageLimitExceededException(
                    String.format("Approved amount INR %s exceeds remaining coverage INR %s for policy %s",
                            request.approvedAmount(), policy.getRemainingCoverage(), policy.getPolicyNumber()),
                    policy.getPolicyNumber(),
                    request.approvedAmount().doubleValue(),
                    policy.getRemainingCoverage().doubleValue()
            );
        }

        policy.setRemainingCoverage(policy.getRemainingCoverage().subtract(request.approvedAmount()));
        claim.setApprovedAmount(request.approvedAmount());
        claim.setDecisionReason(request.reason().strip());
        claim.setStatus(target);
        return toClaimResponse(claim);
    }

    @Transactional
    public ClaimResponse rejectClaim(String claimNumber, ClaimDecisionRequest request) {
        ClaimEntity claim = findClaimOrThrow(claimNumber);
        if (!claim.getStatus().canTransitionTo(ClaimStatus.REJECTED)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Illegal transition from %s to REJECTED for %s", claim.getStatus(), claimNumber),
                    claim.getStatus(),
                    ClaimStatus.REJECTED
            );
        }
        claim.setApprovedAmount(BigDecimal.ZERO);
        claim.setDecisionReason(request.reason().strip());
        claim.setStatus(ClaimStatus.REJECTED);
        return toClaimResponse(claim);
    }

    @Transactional
    public SettlementResponse settleClaim(String claimNumber) {
        ClaimEntity claim = findClaimOrThrow(claimNumber);
        if (settlementRepository.existsByClaim_ClaimNumber(claimNumber) || claim.getStatus() == ClaimStatus.SETTLED) {
            throw new DuplicateEntityException("Claim is already settled: " + claimNumber);
        }
        if (!claim.getStatus().canTransitionTo(ClaimStatus.SETTLED)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Only APPROVED or PARTIALLY_APPROVED claims can be settled; current status: %s", claim.getStatus()),
                    claim.getStatus(),
                    ClaimStatus.SETTLED
            );
        }

        String paymentReference = tokenGeneratorProvider.getObject().nextCode(InsuranceConstants.SETTLEMENT_PREFIX + "-PAY");
        SettlementEntity saved = settlementRepository.save(
                new SettlementEntity(claim, claim.getApprovedAmount(), paymentReference));
        claim.setStatus(ClaimStatus.SETTLED);
        return new SettlementResponse(
                saved.getId(),
                claim.getClaimNumber(),
                saved.getAmountPaid(),
                saved.getPaymentReference(),
                saved.getPaymentDate(),
                saved.getStatus()
        );
    }

    @Transactional(readOnly = true)
    public List<CategoryClaimsRatioResponse> getClaimsRatioByCategory() {
        List<PolicyEntity> policies = policyRepository.findAllWithProduct();
        List<ClaimEntity> claims = claimRepository.findAllWithPolicyAndProduct();

        Map<String, List<PolicyEntity>> policiesByType = policies.stream()
                .collect(Collectors.groupingBy(p -> p.getProduct().getProductType().name()));

        Map<String, BigDecimal> settledByType = claims.stream()
                .filter(c -> c.getStatus() == ClaimStatus.SETTLED && c.getApprovedAmount() != null)
                .collect(Collectors.groupingBy(
                        c -> c.getPolicy().getProduct().getProductType().name(),
                        Collectors.reducing(BigDecimal.ZERO, ClaimEntity::getApprovedAmount, BigDecimal::add)
                ));

        return policiesByType.entrySet().stream()
                .map(entry -> {
                    String type = entry.getKey();
                    long count = entry.getValue().size();
                    BigDecimal totalPremium = entry.getValue().stream()
                            .map(PolicyEntity::getPremiumAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalSettled = settledByType.getOrDefault(type, BigDecimal.ZERO);
                    double ratio = totalPremium.compareTo(BigDecimal.ZERO) > 0
                            ? totalSettled.multiply(BigDecimal.valueOf(100))
                                    .divide(totalPremium, 2, RoundingMode.HALF_UP)
                                    .doubleValue()
                            : 0.0;
                    return new CategoryClaimsRatioResponse(type, count, totalPremium, totalSettled, ratio);
                })
                .sorted(Comparator.comparing(CategoryClaimsRatioResponse::productType))
                .toList();
    }

    private ClaimEntity findClaimOrThrow(String claimNumber) {
        return claimRepository.findByClaimNumberWithPolicy(claimNumber.strip())
                .orElseThrow(() -> new ClaimNotFoundException("Claim not found: " + claimNumber));
    }

    private ClaimResponse toClaimResponse(ClaimEntity c) {
        return new ClaimResponse(
                c.getId(),
                c.getClaimNumber(),
                c.getPolicy().getPolicyNumber(),
                c.getPolicy().getProduct().getProductType().name(),
                c.getClaimAmount(),
                c.getApprovedAmount(),
                c.getDescription(),
                c.getIncidentDate(),
                c.getPriority(),
                c.getStatus(),
                c.getDecisionReason(),
                c.getCreatedAt()
        );
    }
}
