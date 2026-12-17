package com.insurance.jpa.repository;

import com.insurance.jpa.entity.QuoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuoteJpaRepository extends JpaRepository<QuoteEntity, Long> {

    @Query("SELECT q FROM QuoteEntity q JOIN FETCH q.customer JOIN FETCH q.product WHERE q.quoteCode = :quoteCode")
    Optional<QuoteEntity> findByQuoteCodeWithDetails(@Param("quoteCode") String quoteCode);

    @Query("SELECT q FROM QuoteEntity q JOIN FETCH q.customer JOIN FETCH q.product WHERE q.id = :id")
    Optional<QuoteEntity> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT q FROM QuoteEntity q JOIN FETCH q.customer JOIN FETCH q.product ORDER BY q.id DESC")
    List<QuoteEntity> findAllWithDetails();

    @Query("SELECT q FROM QuoteEntity q JOIN FETCH q.customer JOIN FETCH q.product WHERE q.customer.id = :customerId ORDER BY q.id DESC")
    List<QuoteEntity> findByCustomerIdWithDetails(@Param("customerId") Long customerId);

    boolean existsByQuoteCode(String quoteCode);

    boolean existsByCustomer_Id(Long customerId);

    boolean existsByProduct_Id(Long productId);
}
