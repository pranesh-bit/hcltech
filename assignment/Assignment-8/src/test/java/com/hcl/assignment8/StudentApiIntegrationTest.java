package com.hcl.assignment8;

import com.hcl.assignment8.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("StudentController MockMvc Integration Tests")
class StudentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    @Test
    @DisplayName("Full REST lifecycle: POST 201 -> GET 200 -> PATCH 200 -> DELETE 204 -> GET 404")
    void shouldExecuteFullStudentCrudAndGradeLifecycle() throws Exception {
        String createPayload = """
                {
                  "rollNumber": "CS-2026-01",
                  "fullName": "Neha Sharma",
                  "department": "CSE",
                  "marks": 75
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/students/")))
                .andExpect(jsonPath("$.rollNumber").value("CS-2026-01"))
                .andExpect(jsonPath("$.grade").value("DISTINCTION"))
                .andExpect(jsonPath("$.passed").value(true))
                .andReturn();

        String location = createResult.getResponse().getHeader("Location");
        String idSegment = location.substring(location.lastIndexOf('/') + 1);

        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fullName").value("Neha Sharma"));

        mockMvc.perform(get("/api/v1/students/{id}", idSegment))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(75));

        mockMvc.perform(patch("/api/v1/students/{id}/marks", idSegment)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"marks\": 49}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(49))
                .andExpect(jsonPath("$.grade").value("FAIL"))
                .andExpect(jsonPath("$.passed").value(false));

        mockMvc.perform(delete("/api/v1/students/{id}", idSegment))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/students/{id}", idSegment))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Student Not Found"));
    }

    @Test
    @DisplayName("POST returns 400 ProblemDetail on invalid marks and 409 on duplicate roll number")
    void shouldReturnProblemDetailsOnValidationAndConflictErrors() throws Exception {
        String invalidMarksPayload = """
                {
                  "rollNumber": "CS-999",
                  "fullName": "Invalid Marks Student",
                  "department": "IT",
                  "marks": 105
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidMarksPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.marks").value("Marks must not exceed 100"));

        String validPayload = """
                {
                  "rollNumber": "EC-101",
                  "fullName": "Rohan Verma",
                  "department": "ECE",
                  "marks": 50
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.grade").value("PASS"));

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Student"));
    }
}
