package com.insurance.api.controller;

import com.insurance.api.dto.PolicyDtos.*;
import com.insurance.jpa.service.PolicyLifecycleJpaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Quotes & Policies", description = "FR2-FR4 — Quotes, Policy Issuance & Installment Schedules")
public class QuoteAndPolicyController {

    private final PolicyLifecycleJpaService policyService;

    public QuoteAndPolicyController(PolicyLifecycleJpaService policyService) {
        this.policyService = policyService;
    }

    @PostMapping("/quotes")
    @Operation(summary = "Generate an itemized insurance quote (18% GST, 30-day validity)")
    @ApiResponse(responseCode = "201", description = "Quote generated")
    public ResponseEntity<QuoteResponse> generateQuote(@Valid @RequestBody CreateQuoteRequest request) {
        QuoteResponse created = policyService.generateQuote(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{quoteCode}")
                .buildAndExpand(created.quoteCode())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/quotes/{quoteCode}/accept")
    @Operation(summary = "Accept a generated quote before policy issuance")
    public QuoteResponse acceptQuote(@PathVariable String quoteCode) {
        return policyService.acceptQuote(quoteCode);
    }

    @PostMapping("/policies")
    @Operation(summary = "Issue an active policy from an accepted quote and generate installment schedule")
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

    @GetMapping("/policies/{policyNumber}")
    @Operation(summary = "Retrieve policy snapshot and remaining coverage")
    public PolicyResponse getPolicy(@PathVariable String policyNumber) {
        return policyService.getPolicy(policyNumber);
    }

    @GetMapping("/policies/{policyNumber}/installments")
    @Operation(summary = "Nested resource: list premium installment schedule for a policy")
    public List<InstallmentResponse> getInstallments(@PathVariable String policyNumber) {
        return policyService.getInstallments(policyNumber);
    }

    @PostMapping("/policies/{policyNumber}/installments/{installmentNumber}/pay")
    @Operation(summary = "Execute simulated payment for a pending premium installment")
    public InstallmentResponse payInstallment(
            @PathVariable String policyNumber,
            @PathVariable int installmentNumber
    ) {
        return policyService.payInstallment(policyNumber, installmentNumber);
    }
}
