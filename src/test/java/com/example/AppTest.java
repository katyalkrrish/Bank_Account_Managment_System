package com.example;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Unit test for Bank Account Management System App.
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
public class AppTest {
    
    /**
     * Test that the Spring context loads successfully
     */
    @Test
    public void contextLoads() {
        // This test will pass if the Spring context loads without errors
    }
}
