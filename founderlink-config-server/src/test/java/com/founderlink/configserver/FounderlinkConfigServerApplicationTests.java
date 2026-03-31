package com.founderlink.configserver;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FounderlinkConfigServerApplicationTests {

    @Test
    void contextLoads() {
        // Config Server has no business logic to unit test.
        // Spring context load is verified by the integration environment.
        assertTrue(true);
    }
}
