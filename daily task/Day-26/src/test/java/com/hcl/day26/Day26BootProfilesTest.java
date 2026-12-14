package com.hcl.day26;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class Day26BootProfilesTest {

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("dev")
    class DevProfileTests {

        @Autowired
        private MockMvc mockMvc;

        @Test
        void devProfileLoadsDevConfigurationPropertiesAndActuatorHealth() throws Exception {
            mockMvc.perform(get("/api/v1/platform/info"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.serviceName").value("Insurance Domain Starter (DEV)"))
                    .andExpect(jsonPath("$.environment").value("DEVELOPMENT"))
                    .andExpect(jsonPath("$.maxBatchSize").value(10));

            mockMvc.perform(get("/actuator/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("prod")
    class ProdProfileTests {

        @Autowired
        private MockMvc mockMvc;

        @Test
        void prodProfileSwitchesConfigurationPropertiesCleanly() throws Exception {
            mockMvc.perform(get("/api/v1/platform/info"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.serviceName").value("Insurance Domain Starter (PROD)"))
                    .andExpect(jsonPath("$.environment").value("PRODUCTION"))
                    .andExpect(jsonPath("$.maxBatchSize").value(250));
        }
    }
}
