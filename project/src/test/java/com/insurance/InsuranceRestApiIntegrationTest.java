package com.insurance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.insurance.config.InsuranceBeanConfig.LifecycleRegistry;
import com.insurance.config.InsuranceBeanConfig.ReferenceTokenGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class InsuranceRestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void springCoreBeansScopesAndSeededProductsWork() throws Exception {
        LifecycleRegistry registry = applicationContext.getBean(LifecycleRegistry.class);
        assertTrue(registry.isInitialized());
        assertEquals("insurance-policy-claims-system", registry.getAppName());

        ReferenceTokenGenerator g1 = applicationContext.getBean(ReferenceTokenGenerator.class);
        ReferenceTokenGenerator g2 = applicationContext.getBean(ReferenceTokenGenerator.class);
        assertNotSame(g1, g2, "Prototype-scoped bean must produce distinct instances");

        // Verify ProductDataInitializer seeded Health, Motor, and Life starter products
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(greaterThanOrEqualTo(3)));
    }

    @Test
    void validationAndCustomPolicyNumberConstraintReturnProblemDetail() throws Exception {
        // Invalid product payload -> 400 ProblemDetail with field errors list
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productCode": "AB",
                                  "productName": "",
                                  "productType": "HEALTH",
                                  "coverageLimit": -100,
                                  "basePremium": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(greaterThanOrEqualTo(3)));

        // Custom @ValidPolicyNumber rejection -> 400 ProblemDetail
        mockMvc.perform(post("/api/v1/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "policyNumber": "BAD-POL-123",
                                  "claimAmount": 5000,
                                  "description": "Medical bill",
                                  "incidentDate": "2026-01-10",
                                  "priority": "HIGH"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("policyNumber"));

        // Invalid enum value in JSON ("productType": "insurance") -> 400 ProblemDetail (not 500)
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productCode": "BLD-101",
                                  "productName": "Building",
                                  "productType": "insurance",
                                  "description": "coverage for construction",
                                  "coverageLimit": 400000,
                                  "basePremium": 5000
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid Request Body"))
                .andExpect(jsonPath("$.detail", containsString("HEALTH, MOTOR, LIFE")));
    }

    @Test
    void endToEndMvpLifecycleAndBusinessValidationsWork() throws Exception {
        // 1. Create product -> 201 Created + Location header + deactivate check on separate product
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productCode": "PRD-HLT-99",
                                  "productName": "Health Shield Rest",
                                  "productType": "HEALTH",
                                  "description": "Comprehensive health plan",
                                  "coverageLimit": 500000.00,
                                  "basePremium": 10000.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/products/PRD-HLT-99")))
                .andExpect(jsonPath("$.productCode").value("PRD-HLT-99"));

        // Partial PATCH (basePremium = 12000.00) + XML content negotiation
        mockMvc.perform(patch("/api/v1/products/PRD-HLT-99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"basePremium\": 12000.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.basePremium").value(12000.00));

        mockMvc.perform(get("/api/v1/products/PRD-HLT-99")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));

        // Inactive product cannot be quoted
        mockMvc.perform(delete("/api/v1/products/MTR-COMP-10L"))
                .andExpect(status().isNoContent());

        // 2. Register customer + duplicate email returns 409 Conflict
        MvcResult custRes = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Pranesh Raj",
                                  "email": "pranesh.raj@example.com",
                                  "phone": "9845012345",
                                  "address": "12 Anna Salai, Chennai"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("pranesh.raj@example.com"))
                .andExpect(jsonPath("$.address").value("12 Anna Salai, Chennai"))
                .andReturn();
        long customerId = objectMapper.readTree(custRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Pranesh Duplicate",
                                  "email": "pranesh.raj@example.com",
                                  "phone": "9845012346",
                                  "address": "Chennai"
                                }
                                """))
                .andExpect(status().isConflict());

        // Inactive product quote blocked
        mockMvc.perform(post("/api/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "productCode": "MTR-COMP-10L",
                                  "requestedSumInsured": 300000.00
                                }
                                """.formatted(customerId)))
                .andExpect(status().isUnprocessableEntity());

        // Requested sum insured exceeding product coverage limit blocked
        mockMvc.perform(post("/api/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "productCode": "PRD-HLT-99",
                                  "requestedSumInsured": 700000.00
                                }
                                """.formatted(customerId)))
                .andExpect(status().isUnprocessableEntity());

        // 3. Generate Quote: 12000 * (250000 / 500000) = 6000.00
        MvcResult quoteRes = mockMvc.perform(post("/api/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "productCode": "PRD-HLT-99",
                                  "requestedSumInsured": 250000.00
                                }
                                """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.requestedSumInsured").value(250000.00))
                .andExpect(jsonPath("$.quotedPremium").value(6000.00))
                .andExpect(jsonPath("$.status").value("GENERATED"))
                .andReturn();
        String quoteCode = objectMapper.readTree(quoteRes.getResponse().getContentAsString()).get("quoteCode").asText();

        // Issuing policy before quote acceptance must fail (422)
        LocalDate startDate = LocalDate.now();
        mockMvc.perform(post("/api/v1/policies/issue/" + quoteCode)
                        .param("startDate", startDate.toString()))
                .andExpect(status().isUnprocessableEntity());

        // Accept quote -> Issue policy -> Duplicate policy issuance blocked (409)
        mockMvc.perform(patch("/api/v1/quotes/" + quoteCode + "/accept"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        MvcResult polRes = mockMvc.perform(post("/api/v1/policies/issue/" + quoteCode)
                        .param("startDate", startDate.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sumInsured").value(250000.00))
                .andExpect(jsonPath("$.remainingCoverage").value(250000.00))
                .andExpect(jsonPath("$.premiumAmount").value(6000.00))
                .andExpect(jsonPath("$.endDate").value(startDate.plusYears(1).toString()))
                .andReturn();
        String policyNumber = objectMapper.readTree(polRes.getResponse().getContentAsString()).get("policyNumber").asText();

        mockMvc.perform(post("/api/v1/policies/issue/" + quoteCode))
                .andExpect(status().isConflict());

        // Customer with existing policies/quotes cannot be deleted
        mockMvc.perform(delete("/api/v1/customers/" + customerId))
                .andExpect(status().isUnprocessableEntity());

        // 4. Submit Claim -> Invalid approval directly from SUBMITTED blocked -> Review -> Approve -> Settle -> Duplicate Settlement 409
        MvcResult claimRes = mockMvc.perform(post("/api/v1/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "policyNumber": "%s",
                                  "claimAmount": 100000.00,
                                  "description": "Emergency surgery",
                                  "incidentDate": "%s",
                                  "priority": "URGENT"
                                }
                                """.formatted(policyNumber, startDate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andReturn();
        String claimNumber = objectMapper.readTree(claimRes.getResponse().getContentAsString()).get("claimNumber").asText();

        // Direct approval from SUBMITTED must fail (must move to UNDER_REVIEW first)
        mockMvc.perform(patch("/api/v1/claims/" + claimNumber + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approvedAmount\": 90000.00, \"reason\": \"Skipping review\"}"))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(patch("/api/v1/claims/" + claimNumber + "/review"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(patch("/api/v1/claims/" + claimNumber + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approvedAmount\": 90000.00, \"reason\": \"Approved minus deductible\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/v1/policies/" + policyNumber))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remainingCoverage").value(160000.00));

        // Settle via dedicated Settlements API -> 201 Created, status COMPLETED -> Claim becomes SETTLED
        mockMvc.perform(post("/api/v1/settlements/" + claimNumber))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amountPaid").value(90000.00))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/v1/claims/" + claimNumber))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SETTLED"));

        // Duplicate settlement blocked -> 409 Conflict
        mockMvc.perform(post("/api/v1/settlements/" + claimNumber))
                .andExpect(status().isConflict());

        // Over-coverage claim returns 422 Business Rule Violation
        mockMvc.perform(post("/api/v1/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "policyNumber": "%s",
                                  "claimAmount": 200000.00,
                                  "description": "Exceeds remaining 160000",
                                  "incidentDate": "%s",
                                  "priority": "HIGH"
                                }
                                """.formatted(policyNumber, startDate)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Business Rule Violation"));

        // Submit second valid claim -> Reject with reason -> Settling REJECTED claim blocked
        MvcResult rejectedClaimRes = mockMvc.perform(post("/api/v1/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "policyNumber": "%s",
                                  "claimAmount": 25000.00,
                                  "description": "Dental checkup",
                                  "incidentDate": "%s"
                                }
                                """.formatted(policyNumber, startDate)))
                .andExpect(status().isCreated())
                .andReturn();
        String rejectedClaimNumber = objectMapper.readTree(rejectedClaimRes.getResponse().getContentAsString()).get("claimNumber").asText();

        mockMvc.perform(patch("/api/v1/claims/" + rejectedClaimNumber + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"Excluded under standard plan\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));

        mockMvc.perform(post("/api/v1/settlements/" + rejectedClaimNumber))
                .andExpect(status().isUnprocessableEntity());

        // 5. Reports & OpenAPI 3.0 Spec
        mockMvc.perform(get("/api/v1/reports/claims-ratio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productType").value("HEALTH"))
                .andExpect(jsonPath("$[0].totalSettledClaims").value(90000.00));

        MvcResult openApiRes = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode openApi = objectMapper.readTree(openApiRes.getResponse().getContentAsString());
        assertTrue(openApi.has("openapi"));
        assertTrue(openApi.get("paths").has("/api/v1/products"));
        assertTrue(openApi.get("paths").has("/api/v1/claims"));
        assertTrue(openApi.get("paths").has("/api/v1/settlements/{claimIdOrNumber}"));
        assertEquals(
                "Aarav Sharma",
                openApi.at("/components/schemas/CreateCustomerRequest/properties/fullName/example").asText());

        Files.writeString(
                Path.of("docs/openapi.json"),
                objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(openApi));
    }
}
