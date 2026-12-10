package com.insurance.api.controller;

import com.insurance.api.dto.ClaimDtos.CategoryClaimsRatioResponse;
import com.insurance.jpa.service.ClaimWorkflowJpaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Reports", description = "FR8 — Financial & Claims Ratio Analytics")
public class ReportController {

    private final ClaimWorkflowJpaService claimService;

    public ReportController(ClaimWorkflowJpaService claimService) {
        this.claimService = claimService;
    }

    @GetMapping(value = "/claims-ratio", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Get Paid-Claims-to-Collected-Premiums ratio grouped by product category")
    public List<CategoryClaimsRatioResponse> getClaimsRatioByCategory() {
        return claimService.getClaimsRatioByCategory();
    }
}
