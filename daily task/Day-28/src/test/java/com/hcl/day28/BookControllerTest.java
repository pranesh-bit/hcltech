package com.hcl.day28;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crudSearchLocationAndNoContentWorkCorrectly() throws Exception {
        // List seeded books & filter with query parameters
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        mockMvc.perform(get("/api/v1/books").param("author", "Bloch").param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));

        // Create book -> 201 Created + Location header
        MvcResult createRes = mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "isbn": "978-0596009205",
                                  "title": "Head First Java",
                                  "author": "Kathy Sierra",
                                  "publicationYear": 2022,
                                  "available": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/books/4")))
                .andExpect(jsonPath("$.title").value("Head First Java"))
                .andReturn();
        long id = objectMapper.readTree(createRes.getResponse().getContentAsString()).get("id").asLong();

        // GET by ID, PUT replace, PATCH partial, DELETE 204
        mockMvc.perform(get("/api/v1/books/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("978-0596009205"));

        mockMvc.perform(put("/api/v1/books/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "isbn": "978-0596009205",
                                  "title": "Head First Java (3rd Edition)",
                                  "author": "Kathy Sierra & Bert Bates",
                                  "publicationYear": 2023,
                                  "available": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicationYear").value(2023));

        mockMvc.perform(patch("/api/v1/books/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        mockMvc.perform(delete("/api/v1/books/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/books/" + id))
                .andExpect(status().isNotFound());
    }
}
