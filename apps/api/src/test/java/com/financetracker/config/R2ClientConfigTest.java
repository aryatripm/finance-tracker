package com.financetracker.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class R2ClientConfigTest {

    @Test
    void testBeansCreationWithDefaults() {
        R2Properties properties = new R2Properties();
        R2ClientConfig config = new R2ClientConfig(properties);
        assertNotNull(config.s3Client());
        assertNotNull(config.s3Presigner());
    }
}
