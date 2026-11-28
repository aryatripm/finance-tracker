package com.financetracker.features.auth.service;

import com.financetracker.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class LogoutServiceTest extends BaseIntegrationTest {

    @Autowired
    private LogoutService service;

    @Test
    void contextLoads() {
        // Basic generated test template
        org.junit.jupiter.api.Assertions.assertNotNull(service);
    }
}
