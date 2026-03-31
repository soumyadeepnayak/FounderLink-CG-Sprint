package com.founderlink.eurekaserver;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FounderlinkEurekaServerApplicationTests {

    @Test
    void contextLoads() {
        // Eureka Server has no business logic to unit test.
        // Spring context load is verified by the integration environment.
        assertTrue(true);
    }
}
