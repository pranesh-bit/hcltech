package com.hcl.day38;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.day38.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Day38JwtIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @Test
    void jwtLoginFiveMinuteExpiryRefreshLogoutTamperingAndIdorWork() throws Exception {
        // 1. Login -> receives 5-minute (300s) access token + refresh token
        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"alice123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresInSeconds").value(300))
                .andReturn();
        JsonNode tokens = objectMapper.readTree(loginRes.getResponse().getContentAsString());
        String accessToken = tokens.get("accessToken").asText();
        String refreshToken = tokens.get("refreshToken").asText();
        assertEquals(3, accessToken.split("\\.").length);

        // 2. Ownership (IDOR) check: alice reads her own order (101 -> 200), blocked from bob's (102 -> 403)
        mockMvc.perform(get("/api/v1/orders/101")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookTitle").value("Effective Java"));

        mockMvc.perform(get("/api/v1/orders/102")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());

        // 3. Tampered token rejected -> 401
        String tampered = accessToken.substring(0, accessToken.length() - 3) + "XYZ";
        mockMvc.perform(get("/api/v1/orders/101")
                        .header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());

        // 4. Expired access token rejected -> 401
        String expiredAccess = jwtService.generateTokenWithTtl("alice", List.of("ROLE_USER"), -1000L);
        mockMvc.perform(get("/api/v1/orders/101")
                        .header("Authorization", "Bearer " + expiredAccess))
                .andExpect(status().isUnauthorized());

        // 5. Refresh produces rotated tokens; old refresh is revoked; logout revokes new refresh
        MvcResult refreshRes = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(refreshToken)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode rotated = objectMapper.readTree(refreshRes.getResponse().getContentAsString());
        String newAccess = rotated.get("accessToken").asText();
        String newRefresh = rotated.get("refreshToken").asText();

        mockMvc.perform(get("/api/v1/orders/101")
                        .header("Authorization", "Bearer " + newAccess))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(newRefresh)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(newRefresh)))
                .andExpect(status().isUnauthorized());
    }
}
