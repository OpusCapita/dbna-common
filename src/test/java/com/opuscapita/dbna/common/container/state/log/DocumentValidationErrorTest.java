package com.opuscapita.dbna.common.container.state.log;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DocumentValidationErrorTest {

    @Test
    void shouldKeepExplicitIdentifierWhenNotNA() {
        DocumentValidationError error = new DocumentValidationError()
                .withIdentifier("ID-123")
                .withText("some text [OTHER]");

        assertEquals("ID-123", error.getIdentifier());
    }

    @Test
    void shouldExtractIdentifierFromTextWhenIdentifierIsNA() {
        DocumentValidationError error = new DocumentValidationError()
                .withIdentifier("N/A")
                .withText("Rule failed [RULE-42]");

        assertEquals("RULE-42", error.getIdentifier());
    }

    @Test
    void shouldBuildHumanReadableDetailsString() {
        DocumentValidationError error = new DocumentValidationError()
                .withTest("count(//cbc:ID) > 0")
                .withFlag("fatal")
                .withLocation("/Invoice[1]")
                .withIdentifier("R-7")
                .withText("Missing invoice id");

        assertEquals(
                "count(//cbc:ID) > 0 [fatal]  at /Invoice[1] (R-7); Missing invoice id",
                error.getDetails());
    }
}

