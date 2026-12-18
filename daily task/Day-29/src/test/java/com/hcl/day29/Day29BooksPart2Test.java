package com.hcl.day29;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Day29BooksPart2Test {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contentNegotiationJsonAndXmlPatchAndNestedAuthorsWork() throws Exception {
        // Content negotiation: JSON vs XML on GET /books/{id} and GET /books
        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Effective Java"));

        mockMvc.perform(get("/api/v1/books/1").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<title>Effective Java</title>")));

        // Partial PATCH updates only supplied field while preserving title & author
        mockMvc.perform(patch("/api/v1/books/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{\"available\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.publicationYear").value(2008))
                .andExpect(jsonPath("$.available").value(true));

        // Nested resource: /api/v1/authors/{authorId}/books returns Joshua Bloch's 2 books
        mockMvc.perform(get("/api/v1/authors/1/books").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.books[0].authorName").value("Joshua Bloch"));

        mockMvc.perform(get("/api/v1/authors/99/books"))
                .andExpect(status().isNotFound());
    }
}
