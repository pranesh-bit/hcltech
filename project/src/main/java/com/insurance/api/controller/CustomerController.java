package com.insurance.api.controller;

import com.insurance.api.dto.CustomerDtos.CreateCustomerRequest;
import com.insurance.api.dto.CustomerDtos.CustomerResponse;
import com.insurance.api.dto.PolicyDtos.PolicyResponse;
import com.insurance.jpa.service.PolicyLifecycleJpaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customers", description = "Policyholder registration and nested policy portfolio")
public class CustomerController {

    private final PolicyLifecycleJpaService policyService;

    public CustomerController(PolicyLifecycleJpaService policyService) {
        this.policyService = policyService;
    }

    @PostMapping
    @Operation(summary = "Register a new policyholder")
    @ApiResponse(responseCode = "201", description = "Customer registered")
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse created = policyService.registerCustomer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "List registered customers (PII email masked)")
    public Page<CustomerResponse> listCustomers(@PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return policyService.listCustomers(pageable);
    }

    @GetMapping("/{customerId}/policies")
    @Operation(summary = "Nested resource: list paginated policies belonging to a customer")
    public Page<PolicyResponse> listCustomerPolicies(
            @PathVariable Long customerId,
            @PageableDefault(size = 10, sort = "startDate") Pageable pageable
    ) {
        return policyService.listCustomerPolicies(customerId, pageable);
    }
}
