package com.insurance.api.controller;

import com.insurance.api.dto.ClaimDtos.*;
import com.insurance.exception.CoverageLimitExceededException;
import com.insurance.jpa.service.ClaimWorkflowJpaService;
import com.insurance.model.ClaimStatus;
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
@RequestMapping("/api/v1/claims")
@Tag(name = "Claims Workflow", description = "FR5-FR7 — Claim submission, multi-stage state machine & settlements")
public class ClaimController {

    private final ClaimWorkflowJpaService claimService;

    public ClaimController(ClaimWorkflowJpaService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @Operation(summary = "Submit an insurance claim against an active policy")
    @ApiResponse(responseCode = "201", description = "Claim submitted")
    @ApiResponse(responseCode = "422", description = "Coverage limit or incident date validation failed")
    public ResponseEntity<ClaimResponse> submitClaim(@Valid @RequestBody SubmitClaimRequest request)
            throws CoverageLimitExceededException {
        ClaimResponse created = claimService.submitClaim(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{claimNumber}")
                .buildAndExpand(created.claimNumber())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "List claims with pagination and optional ClaimStatus filter")
    public Page<ClaimResponse> listClaims(
            @RequestParam(required = false) ClaimStatus status,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable
    ) {
        return claimService.listClaims(status, pageable);
    }

    @GetMapping("/{claimNumber}")
    @Operation(summary = "Get real-time claim status and decision remarks")
    public ClaimResponse getClaim(@PathVariable String claimNumber) {
        return claimService.getClaim(claimNumber);
    }

    @PatchMapping("/{claimNumber}/stage")
    @Operation(summary = "Transition claim across valid ClaimStatus workflow stages")
    public ClaimResponse transitionStage(
            @PathVariable String claimNumber,
            @Valid @RequestBody ClaimStageRequest request
    ) {
        return claimService.transitionStage(claimNumber, request);
    }

    @PostMapping("/{claimNumber}/approve")
    @Operation(summary = "Approve full or partial claim amount and deduct remaining policy coverage")
    public ClaimResponse approveClaim(
            @PathVariable String claimNumber,
            @Valid @RequestBody ClaimDecisionRequest request
    ) throws CoverageLimitExceededException {
        return claimService.approveClaim(claimNumber, request);
    }

    @PostMapping("/{claimNumber}/reject")
    @Operation(summary = "Reject a claim with a mandatory decision reason")
    public ClaimResponse rejectClaim(
            @PathVariable String claimNumber,
            @Valid @RequestBody ClaimDecisionRequest request
    ) {
        return claimService.rejectClaim(claimNumber, request);
    }

    @PostMapping("/{claimNumber}/settle")
    @Operation(summary = "Authorize duplicate-free settlement payout for an approved claim")
    @ApiResponse(responseCode = "200", description = "Settlement executed")
    @ApiResponse(responseCode = "409", description = "Claim already settled")
    public SettlementResponse settleClaim(@PathVariable String claimNumber) {
        return claimService.settleClaim(claimNumber);
    }
}
