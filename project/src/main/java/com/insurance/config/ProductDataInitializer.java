package com.insurance.config;

import com.insurance.jpa.entity.ProductEntity;
import com.insurance.jpa.repository.ProductJpaRepository;
import com.insurance.model.ProductType;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds starter insurance products on application startup only when the products table is empty.
 */
@Component
public class ProductDataInitializer implements CommandLineRunner {

    private final ProductJpaRepository productRepository;

    public ProductDataInitializer(ProductJpaRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        List<ProductEntity> starterProducts = List.of(
                new ProductEntity(
                        "HLT-STD-500",
                        "Health Shield Standard",
                        ProductType.HEALTH,
                        "Comprehensive hospitalization and critical illness cover",
                        new BigDecimal("500000.00"),
                        new BigDecimal("10000.00")
                ),
                new ProductEntity(
                        "MTR-COMP-10L",
                        "Motor Drive Comprehensive",
                        ProductType.MOTOR,
                        "Own damage and third-party motor vehicle protection",
                        new BigDecimal("1000000.00"),
                        new BigDecimal("15000.00")
                ),
                new ProductEntity(
                        "LIF-TERM-50L",
                        "Life Secure Term Plan",
                        ProductType.LIFE,
                        "Pure term life protection for family financial security",
                        new BigDecimal("5000000.00"),
                        new BigDecimal("25000.00")
                )
        );
        productRepository.saveAll(starterProducts);
    }
}
