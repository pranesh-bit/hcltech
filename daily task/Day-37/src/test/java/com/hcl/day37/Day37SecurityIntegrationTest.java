package com.hcl.day37;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Day37SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void roleBasedAccessAndCustom401And403JsonResponsesWork() throws Exception {
        // Public endpoint accessible without credentials
        mockMvc.perform(get("/api/v1/public/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        // Unauthenticated protected request -> custom 401 JSON
        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));

        // In-DB BCrypt USER can GET /books, but gets 403 JSON on POST /books and @PreAuthorize /admin/audit
        mockMvc.perform(get("/api/v1/books")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("reader", "reader123")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/books")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("reader", "reader123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"DDD\",\"author\":\"Eric Evans\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"));

        mockMvc.perform(get("/api/v1/admin/audit")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("reader", "reader123")))
                .andExpect(status().isForbidden());

        // In-DB BCrypt ADMIN gets 201 on POST, 200 on @PreAuthorize audit, and 204 on DELETE
        mockMvc.perform(post("/api/v1/books")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("librarian", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"DDD\",\"author\":\"Eric Evans\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/admin/audit")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("librarian", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access").value("ADMIN_ONLY"));

        mockMvc.perform(delete("/api/v1/books/3")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic("librarian", "admin123")))
                .andExpect(status().isNoContent());
    }
}
