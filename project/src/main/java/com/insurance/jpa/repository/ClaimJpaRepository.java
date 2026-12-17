package com.insurance.jpa.repository;

import com.insurance.jpa.entity.ClaimEntity;
import com.insurance.model.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ClaimJpaRepository extends JpaRepository<ClaimEntity, Long> {

    @Query("SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product WHERE c.claimNumber = :claimNumber")
    Optional<ClaimEntity> findByClaimNumberWithPolicy(@Param("claimNumber") String claimNumber);

    boolean existsByClaimNumber(String claimNumber);

    @Query("SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product WHERE c.id = :id")
    Optional<ClaimEntity> findByIdWithPolicy(@Param("id") Long id);

    @Query(value = "SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product WHERE p.id = :policyId",
           countQuery = "SELECT COUNT(c) FROM ClaimEntity c WHERE c.policy.id = :policyId")
    Page<ClaimEntity> findByPolicyIdWithDetails(@Param("policyId") Long policyId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(c.approvedAmount), 0) FROM ClaimEntity c WHERE c.policy.id = :policyId AND c.status IN :statuses")
    BigDecimal sumApprovedAmountsByPolicyId(@Param("policyId") Long policyId, @Param("statuses") Collection<ClaimStatus> statuses);

    @Query(value = "SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product WHERE c.status = :status",
           countQuery = "SELECT COUNT(c) FROM ClaimEntity c WHERE c.status = :status")
    Page<ClaimEntity> findByStatusWithDetails(@Param("status") ClaimStatus status, Pageable pageable);

    @Query(value = "SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product",
           countQuery = "SELECT COUNT(c) FROM ClaimEntity c")
    Page<ClaimEntity> findAllWithDetails(Pageable pageable);

    @Query("SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product")
    List<ClaimEntity> findAllWithPolicyAndProduct();
}
