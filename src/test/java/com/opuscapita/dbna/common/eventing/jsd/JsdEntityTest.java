package com.opuscapita.dbna.common.eventing.jsd;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsdEntityTest {

    @Test
    void shouldEscapeJsonText() {
        JsdEntity entity = new JsdEntity("short", "details", "customer");

        String escaped = entity.escape("line\n\"quoted\"");

        assertEquals("line\\n\\\"quoted\\\"", escaped);
    }

    @Test
    void shouldBuildValidJsonPayload() {
        JsdEntity entity = new JsdEntity("short", "details", "customer");

        String json = entity.getAsJSON();

        assertTrue(json.contains("\"project\""));
        assertTrue(json.contains("\"summary\": \"short\""));
        assertTrue(json.contains("\"description\": \"details\""));
    }

    @Test
    void shouldTruncateSummaryTo254Chars() {
        String longSummary = "a".repeat(300);
        JsdEntity entity = new JsdEntity(longSummary, "details", "customer");

        String json = entity.getAsJSON();

        String expectedSummary = "\"summary\": \"" + "a".repeat(254) + "\"";
        assertTrue(json.contains(expectedSummary));
    }
}

