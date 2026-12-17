package com.insurance.jpa.repository;

import com.insurance.jpa.entity.SettlementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SettlementJpaRepository extends JpaRepository<SettlementEntity, Long> {

    Optional<SettlementEntity> findByClaim_ClaimNumber(String claimNumber);

    Optional<SettlementEntity> findByClaim_Id(Long claimId);

    boolean existsByClaim_ClaimNumber(String claimNumber);

    boolean existsByClaim_Id(Long claimId);

    boolean existsByPaymentReference(String paymentReference);

    @Query("SELECT s FROM SettlementEntity s JOIN FETCH s.claim ORDER BY s.paymentDate DESC")
    List<SettlementEntity> findAllWithClaimOrderByPaymentDateDesc();

    @Query("SELECT s FROM SettlementEntity s JOIN FETCH s.claim WHERE s.id = :id")
    Optional<SettlementEntity> findByIdWithClaim(@Param("id") Long id);

    @Query("SELECT s FROM SettlementEntity s JOIN FETCH s.claim c WHERE c.id = :claimId")
    Optional<SettlementEntity> findByClaimIdWithClaim(@Param("claimId") Long claimId);

    @Query("SELECT s FROM SettlementEntity s JOIN FETCH s.claim c WHERE c.claimNumber = :claimNumber")
    Optional<SettlementEntity> findByClaimNumberWithClaim(@Param("claimNumber") String claimNumber);

    List<SettlementEntity> findAllByOrderByPaymentDateDesc();
}
