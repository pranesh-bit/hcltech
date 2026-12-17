package com.insurance.api.controller;

import com.insurance.api.dto.CustomerDtos.CreateCustomerRequest;
import com.insurance.api.dto.CustomerDtos.CustomerResponse;
import com.insurance.api.dto.PolicyDtos.PolicyResponse;
import com.insurance.api.dto.PolicyDtos.QuoteResponse;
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
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customers", description = "Customer registration, profile management, and portfolio lookup")
public class CustomerController {

    private final PolicyLifecycleJpaService policyService;

    public CustomerController(PolicyLifecycleJpaService policyService) {
        this.policyService = policyService;
    }

    @PostMapping
    @Operation(summary = "Register a new customer")
    @ApiResponse(responseCode = "201", description = "Customer registered")
    @ApiResponse(responseCode = "409", description = "Email already registered")
    public ResponseEntity<CustomerResponse> registerCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse created = policyService.registerCustomer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "List registered customers")
    public Page<CustomerResponse> listCustomers(@PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return policyService.listCustomers(pageable);
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer details by ID")
    @ApiResponse(responseCode = "200", description = "Customer found")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public CustomerResponse getCustomer(@PathVariable Long customerId) {
        return policyService.getCustomer(customerId);
    }

    @PutMapping("/{customerId}")
    @Operation(summary = "Update an existing customer")
    public CustomerResponse updateCustomer(
            @PathVariable Long customerId,
            @Valid @RequestBody CreateCustomerRequest request
    ) {
        return policyService.updateCustomer(customerId, request);
    }

    @DeleteMapping("/{customerId}")
    @Operation(summary = "Delete a customer without existing quotes or policies")
    @ApiResponse(responseCode = "204", description = "Customer deleted")
    @ApiResponse(responseCode = "422", description = "Customer has dependent quotes or policies")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long customerId) {
        policyService.deleteCustomer(customerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{customerId}/quotes")
    @Operation(summary = "List quotes generated for a customer")
    public List<QuoteResponse> listCustomerQuotes(@PathVariable Long customerId) {
        return policyService.listCustomerQuotes(customerId);
    }

    @GetMapping("/{customerId}/policies")
    @Operation(summary = "List paginated policies belonging to a customer")
    public Page<PolicyResponse> listCustomerPolicies(
            @PathVariable Long customerId,
            @PageableDefault(size = 10, sort = "startDate") Pageable pageable
    ) {
        return policyService.listCustomerPolicies(customerId, pageable);
    }
}
