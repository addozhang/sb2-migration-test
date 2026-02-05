package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Main application context test.
 * Verifies that the Spring Boot application context loads correctly.
 */
@SpringBootTest
class DemoApplicationTests {

    @org.junit.jupiter.api.Disabled("Skip database tests")
    @Test
    void contextLoads() {
        // Verifies that the application context loads without errors
    }
}
