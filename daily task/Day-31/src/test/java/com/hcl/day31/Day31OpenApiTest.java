package com.hcl.day31;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Day31OpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void exportsAndValidatesOpenApi3SpecWithExamplesAndErrors() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String rawJson = result.getResponse().getContentAsString();
        JsonNode spec = objectMapper.readTree(rawJson);

        assertTrue(spec.get("openapi").asText().startsWith("3.0"), "Expected OpenAPI 3.0.x version");
        assertTrue(spec.has("info"));
        assertTrue(spec.get("paths").has("/api/v1/books"));
        assertTrue(spec.get("paths").has("/api/v1/books/{id}"));

        JsonNode postResponses = spec.get("paths").get("/api/v1/books").get("post").get("responses");
        assertTrue(postResponses.has("201"));
        assertTrue(postResponses.has("400"));
        assertTrue(postResponses.has("409"));

        JsonNode bookSchema = spec.get("components").get("schemas").get("CreateBookRequest");
        assertNotNull(bookSchema);
        assertEquals("978-0134685991", bookSchema.get("properties").get("isbn").get("example").asText());

        // Export pretty-printed validated OpenAPI spec directly to openapi.json
        String pretty = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(spec);
        Files.writeString(Path.of("openapi.json"), pretty);
    }
}
