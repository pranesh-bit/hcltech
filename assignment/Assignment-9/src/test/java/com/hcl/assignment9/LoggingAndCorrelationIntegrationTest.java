package com.hcl.assignment9;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class LoggingAndCorrelationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void logsStartupValidationFailureAndServiceFailureWithCorrelationIdAndNoSecrets(CapturedOutput output)
            throws Exception {
        // 1. Valid registration with explicit correlation ID + Bearer header (must NEVER appear in logs)
        mockMvc.perform(post("/api/v1/accounts")
                        .header("X-Correlation-Id", "corr-req-1001")
                        .header("Authorization", "Bearer top-secret-jwt-value")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"pranesh.user\",\"password\":\"SecretPass@99\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("X-Correlation-Id", "corr-req-1001"));

        // 2. Bean Validation failure -> WARN with field names only
        mockMvc.perform(post("/api/v1/accounts")
                        .header("X-Correlation-Id", "corr-req-1002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("X-Correlation-Id", "corr-req-1002"));

        // 3. Downstream service failure -> ERROR with stack trace & correlationId
        mockMvc.perform(post("/api/v1/accounts?failService=true")
                        .header("X-Correlation-Id", "corr-req-1003")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"arun.user\",\"password\":\"SecretPass@99\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(header().string("X-Correlation-Id", "corr-req-1003"));

        String logs = output.getAll();
        assertTrue(logs.contains("Application started"));
        assertTrue(logs.contains("[corr=corr-req-1001]"));
        assertTrue(logs.contains("[corr=corr-req-1002]"));
        assertTrue(logs.contains("WARN"));
        assertTrue(logs.contains("[corr=corr-req-1003]"));
        assertTrue(logs.contains("ERROR"));

        // Log sanitization assertions: secrets & tokens MUST NEVER be logged
        assertFalse(logs.contains("SecretPass@99"), "Raw password must never appear in logs");
        assertFalse(logs.contains("top-secret-jwt-value"), "Bearer token must never appear in logs");
    }
}
