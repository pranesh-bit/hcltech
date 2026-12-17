package com.insurance.jpa.repository;

import com.insurance.jpa.entity.ProductEntity;
import com.insurance.model.ProductType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {

    Optional<ProductEntity> findByProductCodeIgnoreCase(String productCode);

    boolean existsByProductCodeIgnoreCase(String productCode);

    Page<ProductEntity> findByActiveTrue(Pageable pageable);

    Page<ProductEntity> findByProductTypeAndActiveTrue(ProductType productType, Pageable pageable);

    Page<ProductEntity> findByProductType(ProductType productType, Pageable pageable);
}
