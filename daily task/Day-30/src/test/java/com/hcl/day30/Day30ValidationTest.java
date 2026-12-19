package com.hcl.day30;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Day30ValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validationErrorsCustomIsbnAndProblemDetailWorkCorrectly() throws Exception {
        // Invalid ISBN, email, negative price, short title -> 400 ProblemDetail (never 500)
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "isbn": "BAD-ISBN-12",
                                  "title": "A",
                                  "author": "Test",
                                  "publisherEmail": "not-an-email",
                                  "price": -15.00,
                                  "publicationYear": 2024
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.length()").value(greaterThanOrEqualTo(4)))
                .andExpect(jsonPath("$.errors[*].field", hasItems("isbn", "title", "publisherEmail", "price")));

        // Malformed JSON -> 400 ProblemDetail (never 500)
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed Request"));

        // Duplicate ISBN -> 409 Conflict ProblemDetail
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "isbn": "978-0134685991",
                                  "title": "Effective Java Copy",
                                  "author": "Joshua Bloch",
                                  "publisherEmail": "press@example.com",
                                  "price": 49.99,
                                  "publicationYear": 2018
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Resource"));

        // Missing ID -> 404 Not Found ProblemDetail
        mockMvc.perform(get("/api/v1/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Book Not Found"));
    }
}
