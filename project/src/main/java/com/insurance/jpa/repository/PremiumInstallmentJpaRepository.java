package com.insurance.jpa.repository;

import com.insurance.jpa.entity.PremiumInstallmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PremiumInstallmentJpaRepository extends JpaRepository<PremiumInstallmentEntity, Long> {

    List<PremiumInstallmentEntity> findByPolicy_PolicyNumberOrderByInstallmentNumberAsc(String policyNumber);

    Optional<PremiumInstallmentEntity> findByPolicy_PolicyNumberAndInstallmentNumber(String policyNumber, int installmentNumber);
}
