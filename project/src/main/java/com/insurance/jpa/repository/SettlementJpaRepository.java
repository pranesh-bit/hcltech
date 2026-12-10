package com.insurance.jpa.repository;

import com.insurance.jpa.entity.SettlementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SettlementJpaRepository extends JpaRepository<SettlementEntity, Long> {

    Optional<SettlementEntity> findByClaim_ClaimNumber(String claimNumber);

    boolean existsByClaim_ClaimNumber(String claimNumber);

    List<SettlementEntity> findAllByOrderByPaymentDateDesc();
}
