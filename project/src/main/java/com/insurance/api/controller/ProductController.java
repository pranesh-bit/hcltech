package com.insurance.api.controller;

import com.insurance.api.dto.ProductDtos.CreateProductRequest;
import com.insurance.api.dto.ProductDtos.PatchProductRequest;
import com.insurance.api.dto.ProductDtos.ProductResponse;
import com.insurance.jpa.service.ProductCatalogJpaService;
import com.insurance.model.ProductType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Insurance product catalog management")
public class ProductController {

    private final ProductCatalogJpaService productService;

    public ProductController(ProductCatalogJpaService productService) {
        this.productService = productService;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "List active insurance products with pagination and optional category filter")
    public Page<ProductResponse> listProducts(
            @RequestParam(required = false) ProductType type,
            @PageableDefault(size = 10, sort = "productCode") Pageable pageable
    ) {
        return productService.listActiveProducts(type, pageable);
    }

    @GetMapping(value = "/type/{type}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "List active insurance products filtered by ProductType (HEALTH, MOTOR, LIFE)")
    public Page<ProductResponse> listProductsByType(
            @PathVariable ProductType type,
            @PageableDefault(size = 10, sort = "productCode") Pageable pageable
    ) {
        return productService.listActiveProducts(type, pageable);
    }

    @GetMapping(value = "/{idOrCode}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Get product details by numeric ID or product code")
    @ApiResponse(responseCode = "200", description = "Product found")
    @ApiResponse(responseCode = "404", description = "Product not found")
    public ProductResponse getProduct(@PathVariable String idOrCode) {
        return productService.getByIdOrCode(idOrCode);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new insurance product")
    @ApiResponse(responseCode = "201", description = "Product created with Location header")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "409", description = "Duplicate product code")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = productService.createProduct(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{code}")
                .buildAndExpand(created.productCode())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{idOrCode}")
    @Operation(summary = "Update an existing insurance product by ID or code")
    public ProductResponse replaceProduct(
            @PathVariable String idOrCode,
            @Valid @RequestBody CreateProductRequest request
    ) {
        return productService.replaceProduct(idOrCode, request);
    }

    @PatchMapping("/{idOrCode}")
    @Operation(summary = "Partially update product attributes without mutating historical policies")
    public ProductResponse patchProduct(
            @PathVariable String idOrCode,
            @Valid @RequestBody PatchProductRequest request
    ) {
        return productService.patchProduct(idOrCode, request);
    }

    @DeleteMapping("/{idOrCode}")
    @Operation(summary = "Soft-deactivate a product instead of deleting referenced records")
    @ApiResponse(responseCode = "204", description = "Product deactivated")
    public ResponseEntity<Void> deactivateProduct(@PathVariable String idOrCode) {
        productService.deactivateProduct(idOrCode);
        return ResponseEntity.noContent().build();
    }
}
