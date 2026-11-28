package com.financetracker.features.apikey.service;

import com.financetracker.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class ApiKeyServiceTest extends BaseIntegrationTest {

    @Autowired
    private ApiKeyService service;

    @Test
    void contextLoads() {
        // Basic generated test template
        org.junit.jupiter.api.Assertions.assertNotNull(service);
    }
}
