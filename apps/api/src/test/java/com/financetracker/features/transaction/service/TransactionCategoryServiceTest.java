package com.financetracker.features.transaction.service;

import com.financetracker.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class TransactionCategoryServiceTest extends BaseIntegrationTest {

    @Autowired
    private TransactionCategoryService service;

    @Test
    void contextLoads() {
        // Basic generated test template
        org.junit.jupiter.api.Assertions.assertNotNull(service);
    }
}
