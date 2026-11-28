
package com.financetracker.features.monitoring.controller;

import com.financetracker.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class SystemMonitorControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getSystemMetrics_unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/monitoring/metrics"))
                .andExpect(status().isUnauthorized());
    }
}
