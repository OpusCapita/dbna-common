package com.opuscapita.dbna.common.eventing.jsd;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class DisabledJsdRestTest {

    @Test
    void shouldDoNothingOnInsert() {
        DisabledJsdRest disabled = new DisabledJsdRest();

        assertDoesNotThrow(() -> disabled.insert(new JsdEntity("short", "details", "customer")));
    }
}

