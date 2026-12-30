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
import com.insurance.model.ClaimPriority;
import com.insurance.model.ClaimStatus;
import com.insurance.model.PolicyStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

/**
 * Coordinates Claim lifecycle (SUBMITTED -> UNDER_REVIEW -> APPROVED/REJECTED -> SETTLED)
 * and Settlement payouts for the MVP monolith.
 */
@Service
public class ClaimWorkflowJpaService {

    private static final Logger log = LoggerFactory.getLogger(ClaimWorkflowJpaService.class);
    private static final List<ClaimStatus> APPROVED_OR_SETTLED =
            List.of(ClaimStatus.APPROVED, ClaimStatus.SETTLED);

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
        PolicyEntity policy = findPolicyOrThrow(request.policyNumber());

        if (request.claimAmount() == null || request.claimAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Claim amount must be greater than zero");
        }
        if (policy.getStatus() != PolicyStatus.ACTIVE) {
            throw new BusinessRuleException(String.format(
                    "Claims can only be submitted against ACTIVE policies; policy %s is %s",
                    policy.getPolicyNumber(), policy.getStatus()));
        }
        if (!policy.isActiveOn(request.incidentDate())) {
            throw new BusinessRuleException(String.format(
                    "Incident date %s falls outside policy %s period (%s to %s)",
                    request.incidentDate(), policy.getPolicyNumber(), policy.getStartDate(), policy.getEndDate()));
        }

        BigDecimal remainingCoverage = calculateRemainingCoverage(policy);
        if (request.claimAmount().compareTo(remainingCoverage) > 0) {
            throw new CoverageLimitExceededException(
                    String.format("Requested claim INR %s exceeds remaining coverage INR %s for policy %s",
                            request.claimAmount(), remainingCoverage, policy.getPolicyNumber()),
                    policy.getPolicyNumber(),
                    request.claimAmount().doubleValue(),
                    remainingCoverage.doubleValue()
            );
        }

        ClaimPriority priority = request.priority() != null ? request.priority() : ClaimPriority.NORMAL;
        String claimNumber;
        do {
            claimNumber = tokenGeneratorProvider.getObject().nextCode(InsuranceConstants.CLAIM_PREFIX);
        } while (claimRepository.existsByClaimNumber(claimNumber));
        ClaimEntity claim = new ClaimEntity(
                claimNumber,
                policy,
                request.claimAmount(),
                request.description().strip(),
                request.incidentDate(),
                priority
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
    public Page<ClaimResponse> listClaimsByPolicy(String policyIdOrNumber, Pageable pageable) {
        PolicyEntity policy = findPolicyOrThrow(policyIdOrNumber);
        return claimRepository.findByPolicyIdWithDetails(policy.getId(), pageable)
                .map(this::toClaimResponse);
    }

    @Transactional(readOnly = true)
    public ClaimResponse getClaim(String claimIdOrNumber) {
        return toClaimResponse(findClaimOrThrow(claimIdOrNumber));
    }

    @Transactional
    public ClaimResponse moveToUnderReview(String claimIdOrNumber) {
        ClaimEntity claim = findClaimOrThrow(claimIdOrNumber);
        if (!claim.getStatus().canTransitionTo(ClaimStatus.UNDER_REVIEW)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Only SUBMITTED claims can move to UNDER_REVIEW; current status: %s",
                            claim.getStatus()),
                    claim.getStatus(),
                    ClaimStatus.UNDER_REVIEW
            );
        }
        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        return toClaimResponse(claim);
    }

    @Transactional(rollbackFor = Exception.class)
    public ClaimResponse approveClaim(String claimIdOrNumber, ApproveClaimRequest request)
            throws CoverageLimitExceededException {
        ClaimEntity claim = findClaimOrThrow(claimIdOrNumber);
        if (request.approvedAmount() == null || request.approvedAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Approved amount must be greater than zero");
        }
        if (request.approvedAmount().compareTo(claim.getClaimAmount()) > 0) {
            throw new IllegalArgumentException("Approved amount cannot exceed requested claim amount");
        }
        if (!claim.getStatus().canTransitionTo(ClaimStatus.APPROVED)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Only UNDER_REVIEW claims can be approved; current status: %s",
                            claim.getStatus()),
                    claim.getStatus(),
                    ClaimStatus.APPROVED
            );
        }

        PolicyEntity policy = claim.getPolicy();
        BigDecimal remainingCoverage = calculateRemainingCoverage(policy);
        if (request.approvedAmount().compareTo(remainingCoverage) > 0) {
            throw new CoverageLimitExceededException(
                    String.format("Approved amount INR %s exceeds remaining coverage INR %s for policy %s",
                            request.approvedAmount(), remainingCoverage, policy.getPolicyNumber()),
                    policy.getPolicyNumber(),
                    request.approvedAmount().doubleValue(),
                    remainingCoverage.doubleValue()
            );
        }

        policy.setRemainingCoverage(remainingCoverage.subtract(request.approvedAmount()));
        claim.setApprovedAmount(request.approvedAmount());
        claim.setDecisionReason(request.reason().strip());
        claim.setStatus(ClaimStatus.APPROVED);
        log.info("Approved claim={} for policy={} amount={}",
                claim.getClaimNumber(), policy.getPolicyNumber(), request.approvedAmount());
        return toClaimResponse(claim);
    }

    @Transactional
    public ClaimResponse rejectClaim(String claimIdOrNumber, RejectClaimRequest request) {
        ClaimEntity claim = findClaimOrThrow(claimIdOrNumber);
        if (!claim.getStatus().canTransitionTo(ClaimStatus.REJECTED)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Illegal transition from %s to REJECTED for %s",
                            claim.getStatus(), claim.getClaimNumber()),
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
    public SettlementResponse settleClaim(String claimIdOrNumber) {
        ClaimEntity claim = findClaimOrThrow(claimIdOrNumber);
        if (settlementRepository.existsByClaim_Id(claim.getId()) || claim.getStatus() == ClaimStatus.SETTLED) {
            throw new DuplicateEntityException("Claim is already settled: " + claim.getClaimNumber());
        }
        if (!claim.getStatus().canTransitionTo(ClaimStatus.SETTLED)) {
            throw new InvalidClaimStatusTransitionException(
                    String.format("Only APPROVED claims can be settled; current status: %s", claim.getStatus()),
                    claim.getStatus(),
                    ClaimStatus.SETTLED
            );
        }

        String paymentReference;
        do {
            paymentReference = tokenGeneratorProvider.getObject().nextCode(InsuranceConstants.SETTLEMENT_PREFIX + "-PAY");
        } while (settlementRepository.existsByPaymentReference(paymentReference));
        SettlementEntity saved = settlementRepository.save(
                new SettlementEntity(claim, claim.getApprovedAmount(), paymentReference));
        claim.setStatus(ClaimStatus.SETTLED);
        log.info("Settled claim={} ref={} amount={}",
                claim.getClaimNumber(), saved.getPaymentReference(), saved.getAmountPaid());
        return toSettlementResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SettlementResponse> listSettlements() {
        return settlementRepository.findAllWithClaimOrderByPaymentDateDesc().stream()
                .map(this::toSettlementResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SettlementResponse getSettlement(Long settlementId) {
        SettlementEntity settlement = settlementRepository.findByIdWithClaim(settlementId)
                .orElseThrow(() -> new ClaimNotFoundException("Settlement not found: " + settlementId));
        return toSettlementResponse(settlement);
    }

    @Transactional(readOnly = true)
    public SettlementResponse getSettlementByClaim(String claimIdOrNumber) {
        ClaimEntity claim = findClaimOrThrow(claimIdOrNumber);
        SettlementEntity settlement = settlementRepository.findByClaimIdWithClaim(claim.getId())
                .orElseThrow(() -> new ClaimNotFoundException("Settlement not found for claim: " + claimIdOrNumber));
        return toSettlementResponse(settlement);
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

    private BigDecimal calculateRemainingCoverage(PolicyEntity policy) {
        BigDecimal totalApproved = claimRepository.sumApprovedAmountsByPolicyId(policy.getId(), APPROVED_OR_SETTLED);
        return policy.getSumInsured().subtract(totalApproved != null ? totalApproved : BigDecimal.ZERO);
    }

    private PolicyEntity findPolicyOrThrow(String policyIdOrNumber) {
        String key = policyIdOrNumber.strip();
        if (isDigits(key)) {
            return policyRepository.findByIdWithDetails(Long.parseLong(key))
                    .or(() -> policyRepository.findByPolicyNumberWithDetails(key))
                    .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyIdOrNumber));
        }
        return policyRepository.findByPolicyNumberWithDetails(key)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyIdOrNumber));
    }

    private ClaimEntity findClaimOrThrow(String claimIdOrNumber) {
        String key = claimIdOrNumber.strip();
        if (isDigits(key)) {
            return claimRepository.findByIdWithPolicy(Long.parseLong(key))
                    .or(() -> claimRepository.findByClaimNumberWithPolicy(key))
                    .orElseThrow(() -> new ClaimNotFoundException("Claim not found: " + claimIdOrNumber));
        }
        return claimRepository.findByClaimNumberWithPolicy(key)
                .orElseThrow(() -> new ClaimNotFoundException("Claim not found: " + claimIdOrNumber));
    }

    private boolean isDigits(String value) {
        return !value.isEmpty() && value.chars().allMatch(Character::isDigit);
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

    private SettlementResponse toSettlementResponse(SettlementEntity s) {
        return new SettlementResponse(
                s.getId(),
                s.getClaim().getClaimNumber(),
                s.getAmountPaid(),
                s.getPaymentReference(),
                s.getPaymentDate(),
                s.getStatus()
        );
    }
}
