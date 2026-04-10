package com.opuscapita.dbna.common.eventing.jsd;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsdConfigurationTest {

    @Test
    void shouldStoreTestValues() {
        JsdConfiguration configuration = new JsdConfiguration();

        configuration.setTestValues("https://jira.example/api", "user1", "pass1");

        assertEquals("https://jira.example/api", configuration.getHttpUrl());
        assertEquals("user1", configuration.getHttpUsername());
        assertEquals("pass1", configuration.getHttpPassword());
    }
}

