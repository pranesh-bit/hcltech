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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class InsuranceRestApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void springCoreBeansScopesAndLifecycleWork() {
        LifecycleRegistry registry = applicationContext.getBean(LifecycleRegistry.class);
        assertTrue(registry.isInitialized());
        assertEquals("insurance-policy-claims-system", registry.getAppName());

        ReferenceTokenGenerator g1 = applicationContext.getBean(ReferenceTokenGenerator.class);
        ReferenceTokenGenerator g2 = applicationContext.getBean(ReferenceTokenGenerator.class);
        assertNotSame(g1, g2, "Prototype-scoped bean must produce distinct instances");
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
    }

    @Test
    void endToEndRestLifecycleWithPaginationXmlNegotiationAndOpenApi() throws Exception {
        // 1. Create product -> 201 Created + Location header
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

        // 2. Partial PATCH + XML content negotiation
        mockMvc.perform(patch("/api/v1/products/PRD-HLT-99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"basePremium\": 12000.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.basePremium").value(12000.00));

        mockMvc.perform(get("/api/v1/products/PRD-HLT-99")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));

        // 3. Register customer (PII email masked in response)
        MvcResult custRes = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Pranesh Raj",
                                  "email": "pranesh.raj@example.com",
                                  "phone": "9845012345",
                                  "governmentId": "ABCDE1234F",
                                  "city": "Chennai"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maskedEmail").value("p***@example.com"))
                .andReturn();
        long customerId = objectMapper.readTree(custRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Generate Quote (12000 * 1.18 = 14160.00) -> Accept Quote -> Issue Policy
        MvcResult quoteRes = mockMvc.perform(post("/api/v1/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "customerId": %d, "productCode": "PRD-HLT-99" }
                                """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quotedPremium").value(14160.00))
                .andReturn();
        String quoteCode = objectMapper.readTree(quoteRes.getResponse().getContentAsString()).get("quoteCode").asText();

        mockMvc.perform(post("/api/v1/quotes/" + quoteCode + "/accept"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        LocalDate startDate = LocalDate.now();
        MvcResult polRes = mockMvc.perform(post("/api/v1/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "quoteCode": "%s",
                                  "startDate": "%s",
                                  "termYears": 1,
                                  "frequency": "QUARTERLY"
                                }
                                """.formatted(quoteCode, startDate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.remainingCoverage").value(500000.00))
                .andReturn();
        String policyNumber = objectMapper.readTree(polRes.getResponse().getContentAsString()).get("policyNumber").asText();

        // Nested customer policies & installments check
        mockMvc.perform(get("/api/v1/customers/" + customerId + "/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].policyNumber").value(policyNumber));

        mockMvc.perform(get("/api/v1/policies/" + policyNumber + "/installments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));

        mockMvc.perform(post("/api/v1/policies/" + policyNumber + "/installments/2/pay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        // 5. Submit Claim -> Transition stages -> Approve -> Settle -> Duplicate Settlement 409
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

        mockMvc.perform(patch("/api/v1/claims/" + claimNumber + "/stage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetStatus\": \"UNDER_VERIFICATION\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/claims/" + claimNumber + "/stage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetStatus\": \"UNDER_ASSESSMENT\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/claims/" + claimNumber + "/stage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetStatus\": \"PENDING_DECISION\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/claims/" + claimNumber + "/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approvedAmount\": 90000.00, \"reason\": \"Approved minus deductible\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PARTIALLY_APPROVED"));

        mockMvc.perform(get("/api/v1/policies/" + policyNumber))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.remainingCoverage").value(410000.00));

        mockMvc.perform(post("/api/v1/claims/" + claimNumber + "/settle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amountPaid").value(90000.00));

        mockMvc.perform(post("/api/v1/claims/" + claimNumber + "/settle"))
                .andExpect(status().isConflict());

        // Over-coverage claim returns 422 Business Rule Violation
        mockMvc.perform(post("/api/v1/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "policyNumber": "%s",
                                  "claimAmount": 450000.00,
                                  "description": "Exceeds remaining 410000",
                                  "incidentDate": "%s",
                                  "priority": "HIGH"
                                }
                                """.formatted(policyNumber, startDate)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Business Rule Violation"));

        // 6. FR8 Report & OpenAPI 3.0 Spec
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
    }
}
