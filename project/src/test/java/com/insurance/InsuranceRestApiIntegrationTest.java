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
    void springCoreBeansScopesAndPublicCatalogWork() throws Exception {
        LifecycleRegistry registry = applicationContext.getBean(LifecycleRegistry.class);
        assertTrue(registry.isInitialized());
        assertEquals("insurance-policy-claims-system", registry.getAppName());

        ReferenceTokenGenerator g1 = applicationContext.getBean(ReferenceTokenGenerator.class);
        ReferenceTokenGenerator g2 = applicationContext.getBean(ReferenceTokenGenerator.class);
        assertNotSame(g1, g2, "Prototype-scoped bean must produce distinct instances");

        // GET /api/v1/products is public and returns seeded Health, Motor, and Life plans
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(greaterThanOrEqualTo(3)));
    }

    @Test
    void jwtLoginRefreshRotationLogoutAndRoleBasedAccessWork() throws Exception {
        // Unauthenticated protected endpoints -> 401 ProblemDetail
        mockMvc.perform(get("/api/v1/customers"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        // Public registration creates a POLICYHOLDER user in JPA
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "new.policyholder",
                                  "email": "new.policyholder@example.com",
                                  "password": "TestPassword@1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roles[0]").value("ROLE_POLICYHOLDER"));

        // Login as POLICYHOLDER -> allowed on /auth/me & /customers, forbidden (403) on admin/officer routes
        JsonNode customerAuth = login("new.policyholder", "TestPassword@1");
        String customerToken = customerAuth.get("accessToken").asText();
        String refreshToken = customerAuth.get("refreshToken").asText();

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("new.policyholder"));

        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productCode": "HLT-TEST-1",
                                  "productName": "Forbidden Test",
                                  "productType": "HEALTH",
                                  "coverageLimit": 100000,
                                  "basePremium": 1000
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));

        mockMvc.perform(post("/api/v1/settlements/CLM-1001")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());

        // Refresh token rotation succeeds once, then reusing the old refresh token returns 401
        MvcResult refreshRes = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        String rotatedRefresh = objectMapper.readTree(refreshRes.getResponse().getContentAsString())
                .get("refreshToken").asText();
        assertNotEquals(refreshToken, rotatedRefresh);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(refreshToken)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));

        // Logout revokes the rotated refresh token -> subsequent refresh returns 401
        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(rotatedRefresh)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(rotatedRefresh)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validationAndCustomPolicyNumberConstraintReturnProblemDetail() throws Exception {
        String adminToken = login("admin", "admin123").get("accessToken").asText();

        // Invalid product payload -> 400 ProblemDetail with field errors list
        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + adminToken)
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
                        .header("Authorization", "Bearer " + adminToken)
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
                        .header("Authorization", "Bearer " + adminToken)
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
    void endToEndMvpLifecycleWithJwtAuthAndOpenApiWorks() throws Exception {
        String adminToken = login("admin", "admin123").get("accessToken").asText();
        String officerToken = login("officer", "officer123").get("accessToken").asText();

        // 1. Admin creates product -> 201 Created + Location header + soft deactivation
        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + adminToken)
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

        // Partial PATCH + XML content negotiation
        mockMvc.perform(patch("/api/v1/products/PRD-HLT-99")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"basePremium\": 12000.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.basePremium").value(12000.00));

        mockMvc.perform(get("/api/v1/products/PRD-HLT-99")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));

        mockMvc.perform(delete("/api/v1/products/MTR-COMP-10L")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // 2. Register customer + duplicate email returns 409 Conflict
        MvcResult custRes = mockMvc.perform(post("/api/v1/customers")
                        .header("Authorization", "Bearer " + adminToken)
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
                .andReturn();
        long customerId = objectMapper.readTree(custRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/customers")
                        .header("Authorization", "Bearer " + adminToken)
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

        // 3. Generate Quote: 12000 * (250000 / 500000) = 6000.00 -> Accept -> Issue Policy
        MvcResult quoteRes = mockMvc.perform(post("/api/v1/quotes")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "productCode": "PRD-HLT-99",
                                  "requestedSumInsured": 250000.00
                                }
                                """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quotedPremium").value(6000.00))
                .andReturn();
        String quoteCode = objectMapper.readTree(quoteRes.getResponse().getContentAsString()).get("quoteCode").asText();

        LocalDate startDate = LocalDate.now();
        mockMvc.perform(patch("/api/v1/quotes/" + quoteCode + "/accept")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        MvcResult polRes = mockMvc.perform(post("/api/v1/policies/issue/" + quoteCode)
                        .header("Authorization", "Bearer " + adminToken)
                        .param("startDate", startDate.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sumInsured").value(250000.00))
                .andExpect(jsonPath("$.premiumAmount").value(6000.00))
                .andReturn();
        String policyNumber = objectMapper.readTree(polRes.getResponse().getContentAsString()).get("policyNumber").asText();

        // Duplicate policy blocked (409); dependent customer delete blocked (422)
        mockMvc.perform(post("/api/v1/policies/issue/" + quoteCode)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/v1/customers/" + customerId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isUnprocessableEntity());

        // 4. Submit Claim -> Claims Officer reviews, approves & settles
        MvcResult claimRes = mockMvc.perform(post("/api/v1/claims")
                        .header("Authorization", "Bearer " + adminToken)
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
                .andReturn();
        String claimNumber = objectMapper.readTree(claimRes.getResponse().getContentAsString()).get("claimNumber").asText();

        mockMvc.perform(patch("/api/v1/claims/" + claimNumber + "/review")
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(patch("/api/v1/claims/" + claimNumber + "/approve")
                        .header("Authorization", "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approvedAmount\": 90000.00, \"reason\": \"Approved minus deductible\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(post("/api/v1/settlements/" + claimNumber)
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amountPaid").value(90000.00))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Duplicate settlement blocked (409)
        mockMvc.perform(post("/api/v1/settlements/" + claimNumber)
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isConflict());

        // 5. Officer views financial report; OpenAPI spec exports cleanly
        mockMvc.perform(get("/api/v1/reports/claims-ratio")
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].totalSettledClaims").value(90000.00));

        MvcResult openApiRes = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode openApi = objectMapper.readTree(openApiRes.getResponse().getContentAsString());
        assertTrue(openApi.has("openapi"));
        assertTrue(openApi.get("paths").has("/api/v1/auth/login"));
        assertTrue(openApi.get("paths").has("/api/v1/settlements/{claimIdOrNumber}"));

        Files.writeString(
                Path.of("docs/openapi.json"),
                objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(openApi));
    }

    @Test
    void customerUpdateQuoteListingAndPolicyCancellationWork() throws Exception {
        String adminToken = login("admin", "admin123").get("accessToken").asText();

        // Register & update customer (positive PUT)
        MvcResult custRes = mockMvc.perform(post("/api/v1/customers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Kavya Menon",
                                  "email": "kavya.menon@example.com",
                                  "phone": "9811122334",
                                  "address": "Kochi"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long customerId = objectMapper.readTree(custRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/v1/customers/" + customerId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Kavya Menon Updated",
                                  "email": "kavya.menon@example.com",
                                  "phone": "9811122335",
                                  "address": "Ernakulam, Kerala"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Kavya Menon Updated"))
                .andExpect(jsonPath("$.phone").value("9811122335"));

        // Quote -> Accept -> Issue -> Cancel policy (positive PATCH /cancel)
        MvcResult quoteRes = mockMvc.perform(post("/api/v1/quotes")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": %d,
                                  "productCode": "HLT-STD-500",
                                  "requestedSumInsured": 250000.00
                                }
                                """.formatted(customerId)))
                .andExpect(status().isCreated())
                .andReturn();
        String quoteCode = objectMapper.readTree(quoteRes.getResponse().getContentAsString()).get("quoteCode").asText();

        mockMvc.perform(patch("/api/v1/quotes/" + quoteCode + "/accept")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        MvcResult polRes = mockMvc.perform(post("/api/v1/policies/issue/" + quoteCode)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andReturn();
        String policyNumber = objectMapper.readTree(polRes.getResponse().getContentAsString()).get("policyNumber").asText();

        mockMvc.perform(patch("/api/v1/policies/" + policyNumber + "/cancel")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // Customer quote & policy lookup endpoints succeed
        mockMvc.perform(get("/api/v1/quotes/customer/" + customerId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/policies/customer/" + customerId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("CANCELLED"));
    }

    @Test
    void missingResourcesAndNegativeAuthAndClaimErrorsReturnProblemDetail() throws Exception {
        String adminToken = login("admin", "admin123").get("accessToken").asText();
        String officerToken = login("officer", "officer123").get("accessToken").asText();

        // Negative Auth: bad password -> 401; duplicate registration -> 409
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "email": "admin@insurance.local",
                                  "password": "TestPassword@1"
                                }
                                """))
                .andExpect(status().isConflict());

        // Negative 404 Not Found checks across customer, policy, claim, and settlement
        mockMvc.perform(get("/api/v1/customers/999999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/policies/POL-DOES-NOT-EXIST")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/claims/CLM-DOES-NOT-EXIST")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/v1/settlements/999999")
                        .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isNotFound());
    }

    private JsonNode login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}
