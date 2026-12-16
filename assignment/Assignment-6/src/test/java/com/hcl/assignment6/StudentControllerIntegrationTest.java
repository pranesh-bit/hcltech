package com.hcl.assignment6;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullCrudLifecycleWorksAcrossAllHttpVerbs() throws Exception {
        // 1. Seeded students listed via GET /api/v1/students
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3));

        // 2. POST create new student -> 201 Created + Location
        MvcResult createRes = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rollNumber": "CSE2026-004",
                                  "fullName": "Divya Krishnan",
                                  "email": "divya.k@college.edu",
                                  "department": "CSE",
                                  "semester": 6,
                                  "cgpa": 8.95
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/students/")))
                .andExpect(jsonPath("$.rollNumber").value("CSE2026-004"))
                .andReturn();
        long createdId = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. GET by ID + department filter
        mockMvc.perform(get("/api/v1/students/" + createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Divya Krishnan"));

        mockMvc.perform(get("/api/v1/students").param("department", "CSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        // 4. PUT full replacement -> 200 OK
        mockMvc.perform(put("/api/v1/students/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rollNumber": "CSE2026-004",
                                  "fullName": "Divya K",
                                  "email": "divya.updated@college.edu",
                                  "department": "CSE",
                                  "semester": 7,
                                  "cgpa": 9.15
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.semester").value(7))
                .andExpect(jsonPath("$.cgpa").value(9.15));

        // 5. PATCH partial update -> 200 OK
        mockMvc.perform(patch("/api/v1/students/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cgpa": 9.25,
                                  "active": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cgpa").value(9.25))
                .andExpect(jsonPath("$.active").value(false));

        // 6. DELETE student -> 204 No Content -> subsequent GET returns 404
        mockMvc.perform(delete("/api/v1/students/" + createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/students/" + createdId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Student Not Found"));
    }

    @Test
    void validationDuplicateHandlingAndOpenApiDocsWorkCorrectly() throws Exception {
        // Bean Validation (@Valid) failure -> 400 ProblemDetail with field error details
        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rollNumber": "X",
                                  "fullName": "",
                                  "email": "not-an-email",
                                  "department": "",
                                  "semester": 12,
                                  "cgpa": 11.5
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.length()").value(greaterThanOrEqualTo(5)));

        // Duplicate rollNumber/email -> 409 Conflict from @ControllerAdvice
        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "rollNumber": "CSE2026-001",
                                  "fullName": "Duplicate Student",
                                  "email": "dup@college.edu",
                                  "department": "CSE",
                                  "semester": 6,
                                  "cgpa": 8.00
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Student Record"));

        // OpenAPI 3.0 spec check (/v3/api-docs)
        MvcResult openApiResult = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode spec = objectMapper.readTree(openApiResult.getResponse().getContentAsString());
        assertTrue(spec.has("openapi"));
        assertTrue(spec.get("paths").has("/api/v1/students"));
        assertTrue(spec.get("paths").has("/api/v1/students/{id}"));
    }
}
