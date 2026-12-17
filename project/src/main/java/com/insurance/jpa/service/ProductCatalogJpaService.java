package com.insurance.jpa.service;

import com.insurance.api.dto.ProductDtos.CreateProductRequest;
import com.insurance.api.dto.ProductDtos.PatchProductRequest;
import com.insurance.api.dto.ProductDtos.ProductResponse;
import com.insurance.exception.DuplicateEntityException;
import com.insurance.exception.PolicyNotFoundException;
import com.insurance.jpa.entity.ProductEntity;
import com.insurance.jpa.repository.ProductJpaRepository;
import com.insurance.model.ProductType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductCatalogJpaService {

    private final ProductJpaRepository productRepository;

    public ProductCatalogJpaService(ProductJpaRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> listActiveProducts(ProductType type, Pageable pageable) {
        Page<ProductEntity> page = (type == null)
                ? productRepository.findByActiveTrue(pageable)
                : productRepository.findByProductTypeAndActiveTrue(type, pageable);
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getByIdOrCode(String idOrCode) {
        return toResponse(findEntityOrThrow(idOrCode));
    }

    @Transactional(readOnly = true)
    public ProductResponse getByCode(String productCode) {
        return toResponse(findEntityOrThrow(productCode));
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        String code = request.productCode().strip().toUpperCase();
        if (productRepository.existsByProductCodeIgnoreCase(code)) {
            throw new DuplicateEntityException("Product code already exists: " + code);
        }
        ProductEntity entity = new ProductEntity(
                code,
                request.productName().strip(),
                request.productType(),
                request.description() == null ? "" : request.description().strip(),
                request.coverageLimit(),
                request.basePremium()
        );
        return toResponse(productRepository.save(entity));
    }

    @Transactional
    public ProductResponse replaceProduct(String productCode, CreateProductRequest request) {
        ProductEntity entity = findEntityOrThrow(productCode);
        entity.setProductName(request.productName().strip());
        entity.setProductType(request.productType());
        entity.setDescription(request.description() == null ? "" : request.description().strip());
        entity.setCoverageLimit(request.coverageLimit());
        entity.setBasePremium(request.basePremium());
        return toResponse(entity);
    }

    @Transactional
    public ProductResponse patchProduct(String productCode, PatchProductRequest request) {
        ProductEntity entity = findEntityOrThrow(productCode);
        if (request.productName() != null && !request.productName().isBlank()) {
            entity.setProductName(request.productName().strip());
        }
        if (request.description() != null) {
            entity.setDescription(request.description().strip());
        }
        if (request.coverageLimit() != null) {
            entity.setCoverageLimit(request.coverageLimit());
        }
        if (request.basePremium() != null) {
            entity.setBasePremium(request.basePremium());
        }
        if (request.active() != null) {
            entity.setActive(request.active());
        }
        return toResponse(entity);
    }

    @Transactional
    public void deactivateProduct(String productCode) {
        ProductEntity entity = findEntityOrThrow(productCode);
        entity.setActive(false);
    }

    public ProductEntity findEntityOrThrow(String idOrCode) {
        String key = idOrCode.strip();
        if (key.chars().allMatch(Character::isDigit) && !key.isEmpty()) {
            return productRepository.findById(Long.parseLong(key))
                    .or(() -> productRepository.findByProductCodeIgnoreCase(key))
                    .orElseThrow(() -> new PolicyNotFoundException("Insurance product not found: " + idOrCode));
        }
        return productRepository.findByProductCodeIgnoreCase(key)
                .orElseThrow(() -> new PolicyNotFoundException("Insurance product not found: " + idOrCode));
    }

    private ProductResponse toResponse(ProductEntity e) {
        return new ProductResponse(
                e.getId(),
                e.getProductCode(),
                e.getProductName(),
                e.getProductType(),
                e.getDescription(),
                e.getCoverageLimit(),
                e.getBasePremium(),
                e.isActive()
        );
    }
}
