package com.insurance.jpa.repository;

import com.insurance.jpa.entity.PolicyEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PolicyJpaRepository extends JpaRepository<PolicyEntity, Long> {

    @Query("SELECT p FROM PolicyEntity p JOIN FETCH p.customer JOIN FETCH p.product WHERE p.policyNumber = :policyNumber")
    Optional<PolicyEntity> findByPolicyNumberWithDetails(@Param("policyNumber") String policyNumber);

    @Query("SELECT p FROM PolicyEntity p JOIN FETCH p.customer JOIN FETCH p.product WHERE p.id = :id")
    Optional<PolicyEntity> findByIdWithDetails(@Param("id") Long id);

    @Query(value = "SELECT p FROM PolicyEntity p JOIN FETCH p.customer JOIN FETCH p.product",
           countQuery = "SELECT COUNT(p) FROM PolicyEntity p")
    Page<PolicyEntity> findAllWithDetails(Pageable pageable);

    Optional<PolicyEntity> findByPolicyNumber(String policyNumber);

    boolean existsByPolicyNumber(String policyNumber);

    boolean existsByQuote_QuoteCode(String quoteCode);

    boolean existsByQuote_Id(Long quoteId);

    boolean existsByCustomer_Id(Long customerId);

    boolean existsByProduct_Id(Long productId);

    @Query(value = "SELECT p FROM PolicyEntity p JOIN FETCH p.customer JOIN FETCH p.product WHERE p.customer.id = :customerId",
           countQuery = "SELECT COUNT(p) FROM PolicyEntity p WHERE p.customer.id = :customerId")
    Page<PolicyEntity> findByCustomerIdWithDetails(@Param("customerId") Long customerId, Pageable pageable);

    @Query("SELECT p FROM PolicyEntity p JOIN FETCH p.product")
    List<PolicyEntity> findAllWithProduct();
}
