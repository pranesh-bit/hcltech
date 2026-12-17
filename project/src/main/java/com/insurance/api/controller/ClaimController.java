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
@Tag(name = "Claims", description = "Claim submission, review, approval, and rejection workflow")
public class ClaimController {

    private final ClaimWorkflowJpaService claimService;

    public ClaimController(ClaimWorkflowJpaService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @Operation(summary = "Submit an insurance claim against an active policy")
    @ApiResponse(responseCode = "201", description = "Claim submitted")
    @ApiResponse(responseCode = "422", description = "Coverage limit, policy status, or incident date validation failed")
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

    @GetMapping("/{claimIdOrNumber}")
    @Operation(summary = "Get claim details and status by ID or claim number")
    public ClaimResponse getClaim(@PathVariable String claimIdOrNumber) {
        return claimService.getClaim(claimIdOrNumber);
    }

    @GetMapping("/policy/{policyIdOrNumber}")
    @Operation(summary = "List claims submitted against a specific policy ID or policy number")
    public Page<ClaimResponse> listClaimsByPolicy(
            @PathVariable String policyIdOrNumber,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable
    ) {
        return claimService.listClaimsByPolicy(policyIdOrNumber, pageable);
    }

    @PatchMapping("/{claimIdOrNumber}/review")
    @Operation(summary = "Move a SUBMITTED claim to UNDER_REVIEW")
    public ClaimResponse reviewClaim(@PathVariable String claimIdOrNumber) {
        return claimService.moveToUnderReview(claimIdOrNumber);
    }

    @RequestMapping(value = "/{claimIdOrNumber}/approve", method = {RequestMethod.POST, RequestMethod.PATCH})
    @Operation(summary = "Approve an UNDER_REVIEW claim and deduct remaining policy coverage")
    public ClaimResponse approveClaim(
            @PathVariable String claimIdOrNumber,
            @Valid @RequestBody ApproveClaimRequest request
    ) throws CoverageLimitExceededException {
        return claimService.approveClaim(claimIdOrNumber, request);
    }

    @RequestMapping(value = "/{claimIdOrNumber}/reject", method = {RequestMethod.POST, RequestMethod.PATCH})
    @Operation(summary = "Reject a SUBMITTED or UNDER_REVIEW claim with a mandatory reason")
    public ClaimResponse rejectClaim(
            @PathVariable String claimIdOrNumber,
            @Valid @RequestBody RejectClaimRequest request
    ) {
        return claimService.rejectClaim(claimIdOrNumber, request);
    }

    @PostMapping("/{claimIdOrNumber}/settle")
    @Operation(summary = "Settle an APPROVED claim (also available via POST /api/v1/settlements/{claimIdOrNumber})")
    @ApiResponse(responseCode = "200", description = "Settlement executed")
    @ApiResponse(responseCode = "409", description = "Claim already settled")
    public SettlementResponse settleClaim(@PathVariable String claimIdOrNumber) {
        return claimService.settleClaim(claimIdOrNumber);
    }
}
