package com.insurance.api.controller;

import com.insurance.api.dto.PolicyDtos.*;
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
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Quotes & Policies", description = "Quote generation, acceptance, policy issuance, and cancellation")
public class QuoteAndPolicyController {

    private final PolicyLifecycleJpaService policyService;

    public QuoteAndPolicyController(PolicyLifecycleJpaService policyService) {
        this.policyService = policyService;
    }

    @PostMapping("/quotes")
    @Operation(summary = "Generate an insurance quote with proportional premium calculation and 30-day validity")
    @ApiResponse(responseCode = "201", description = "Quote generated")
    public ResponseEntity<QuoteResponse> generateQuote(@Valid @RequestBody CreateQuoteRequest request) {
        QuoteResponse created = policyService.generateQuote(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{quoteCode}")
                .buildAndExpand(created.quoteCode())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/quotes")
    @Operation(summary = "List all generated quotes")
    public List<QuoteResponse> listQuotes() {
        return policyService.listQuotes();
    }

    @GetMapping("/quotes/{quoteIdOrCode}")
    @Operation(summary = "Get quote details by ID or quote code")
    public QuoteResponse getQuote(@PathVariable String quoteIdOrCode) {
        return policyService.getQuote(quoteIdOrCode);
    }

    @GetMapping("/quotes/customer/{customerId}")
    @Operation(summary = "Get all quotes for a customer")
    public List<QuoteResponse> listQuotesByCustomer(@PathVariable Long customerId) {
        return policyService.listCustomerQuotes(customerId);
    }

    @RequestMapping(value = "/quotes/{quoteIdOrCode}/accept", method = {RequestMethod.POST, RequestMethod.PATCH})
    @Operation(summary = "Accept a generated, non-expired quote before policy issuance")
    public QuoteResponse acceptQuote(@PathVariable String quoteIdOrCode) {
        return policyService.acceptQuote(quoteIdOrCode);
    }

    @PostMapping("/policies")
    @Operation(summary = "Issue a 1-year active policy from an accepted quote (simulated payment)")
    @ApiResponse(responseCode = "201", description = "Policy issued")
    @ApiResponse(responseCode = "409", description = "Policy already issued for quote")
    public ResponseEntity<PolicyResponse> issuePolicy(@Valid @RequestBody IssuePolicyRequest request) {
        PolicyResponse created = policyService.issuePolicy(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{policyNumber}")
                .buildAndExpand(created.policyNumber())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/policies/issue/{quoteIdOrCode}")
    @Operation(summary = "Issue a 1-year active policy directly using an accepted quote ID or code")
    @ApiResponse(responseCode = "201", description = "Policy issued")
    @ApiResponse(responseCode = "409", description = "Policy already issued for quote")
    public ResponseEntity<PolicyResponse> issuePolicyFromQuote(
            @PathVariable String quoteIdOrCode,
            @RequestParam(required = false) LocalDate startDate
    ) {
        PolicyResponse created = policyService.issuePolicyByQuoteIdOrCode(quoteIdOrCode, startDate);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/policies/{policyNumber}")
                .buildAndExpand(created.policyNumber())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/policies")
    @Operation(summary = "List all policies with pagination")
    public Page<PolicyResponse> listPolicies(@PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return policyService.listPolicies(pageable);
    }

    @GetMapping("/policies/{policyIdOrNumber}")
    @Operation(summary = "Retrieve policy snapshot and remaining coverage by ID or policy number")
    public PolicyResponse getPolicy(@PathVariable String policyIdOrNumber) {
        return policyService.getPolicy(policyIdOrNumber);
    }

    @GetMapping("/policies/customer/{customerId}")
    @Operation(summary = "List paginated policies belonging to a customer")
    public Page<PolicyResponse> listPoliciesByCustomer(
            @PathVariable Long customerId,
            @PageableDefault(size = 10, sort = "startDate") Pageable pageable
    ) {
        return policyService.listCustomerPolicies(customerId, pageable);
    }

    @PatchMapping("/policies/{policyIdOrNumber}/cancel")
    @Operation(summary = "Cancel an active policy")
    public PolicyResponse cancelPolicy(@PathVariable String policyIdOrNumber) {
        return policyService.cancelPolicy(policyIdOrNumber);
    }
}
