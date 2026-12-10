package com.insurance.api.dto;

import com.insurance.model.ProductType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class ProductDtos {

    private ProductDtos() {}

    public record CreateProductRequest(
            @NotBlank(message = "Product code is required")
            @Size(min = 4, max = 30, message = "Product code must be 4-30 characters")
            String productCode,

            @NotBlank(message = "Product name is required")
            @Size(max = 150, message = "Product name must not exceed 150 characters")
            String productName,

            @NotNull(message = "Product type is required")
            ProductType productType,

            @Size(max = 500, message = "Description must not exceed 500 characters")
            String description,

            @NotNull(message = "Coverage limit is required")
            @Positive(message = "Coverage limit must be positive")
            BigDecimal coverageLimit,

            @NotNull(message = "Base annual premium is required")
            @Positive(message = "Base annual premium must be positive")
            BigDecimal basePremium
    ) {}

    public record PatchProductRequest(
            @Size(max = 150, message = "Product name must not exceed 150 characters")
            String productName,

            @Size(max = 500, message = "Description must not exceed 500 characters")
            String description,

            @Positive(message = "Coverage limit must be positive")
            BigDecimal coverageLimit,

            @Positive(message = "Base annual premium must be positive")
            BigDecimal basePremium,

            Boolean active
    ) {}

    public record ProductResponse(
            Long id,
            String productCode,
            String productName,
            ProductType productType,
            String description,
            BigDecimal coverageLimit,
            BigDecimal basePremium,
            boolean active
    ) {}
}
