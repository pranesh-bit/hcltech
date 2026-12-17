package com.insurance.api.controller;

import com.insurance.api.dto.ClaimDtos.SettlementResponse;
import com.insurance.jpa.service.ClaimWorkflowJpaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/settlements")
@Tag(name = "Settlements", description = "Settlement payout recording for approved claims")
public class SettlementController {

    private final ClaimWorkflowJpaService claimService;

    public SettlementController(ClaimWorkflowJpaService claimService) {
        this.claimService = claimService;
    }

    @PostMapping("/{claimIdOrNumber}")
    @Operation(summary = "Settle an APPROVED claim and mark the claim as SETTLED")
    @ApiResponse(responseCode = "201", description = "Settlement recorded")
    @ApiResponse(responseCode = "404", description = "Claim not found")
    @ApiResponse(responseCode = "409", description = "Claim already settled")
    @ApiResponse(responseCode = "422", description = "Claim is not in APPROVED status")
    public ResponseEntity<SettlementResponse> settleClaim(@PathVariable String claimIdOrNumber) {
        SettlementResponse created = claimService.settleClaim(claimIdOrNumber);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/settlements/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "List all recorded claim settlements")
    public List<SettlementResponse> listSettlements() {
        return claimService.listSettlements();
    }

    @GetMapping("/{settlementId}")
    @Operation(summary = "Get settlement details by settlement ID")
    public SettlementResponse getSettlement(@PathVariable Long settlementId) {
        return claimService.getSettlement(settlementId);
    }

    @GetMapping("/claim/{claimIdOrNumber}")
    @Operation(summary = "Get settlement details by claim ID or claim number")
    public SettlementResponse getSettlementByClaim(@PathVariable String claimIdOrNumber) {
        return claimService.getSettlementByClaim(claimIdOrNumber);
    }
}
