package com.insurance.jpa.repository;

import com.insurance.jpa.entity.ClaimEntity;
import com.insurance.model.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClaimJpaRepository extends JpaRepository<ClaimEntity, Long> {

    @Query("SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product WHERE c.claimNumber = :claimNumber")
    Optional<ClaimEntity> findByClaimNumberWithPolicy(@Param("claimNumber") String claimNumber);

    @Query(value = "SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product WHERE c.status = :status",
           countQuery = "SELECT COUNT(c) FROM ClaimEntity c WHERE c.status = :status")
    Page<ClaimEntity> findByStatusWithDetails(@Param("status") ClaimStatus status, Pageable pageable);

    @Query(value = "SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product",
           countQuery = "SELECT COUNT(c) FROM ClaimEntity c")
    Page<ClaimEntity> findAllWithDetails(Pageable pageable);

    @Query("SELECT c FROM ClaimEntity c JOIN FETCH c.policy p JOIN FETCH p.product")
    List<ClaimEntity> findAllWithPolicyAndProduct();
}
