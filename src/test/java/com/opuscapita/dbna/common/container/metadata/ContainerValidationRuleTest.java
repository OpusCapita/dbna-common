package com.opuscapita.dbna.common.container.metadata;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContainerValidationRuleTest {

    @Test
    void shouldBeEqualWhenDocumentAndProcessIdsMatch() {
        ContainerValidationRule a = new ContainerValidationRule();
        a.setId(1);
        a.setDescription("desc-a");
        a.setDocumentId("doc-1");
        a.setProcessId("proc-1");

        ContainerValidationRule b = new ContainerValidationRule();
        b.setId(2);
        b.setDescription("desc-b");
        b.setDocumentId("doc-1");
        b.setProcessId("proc-1");

        assertEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenIdsDifferOrMissing() {
        ContainerValidationRule a = new ContainerValidationRule();
        a.setDocumentId("doc-1");
        a.setProcessId("proc-1");

        ContainerValidationRule b = new ContainerValidationRule();
        b.setDocumentId("doc-2");
        b.setProcessId("proc-1");

        ContainerValidationRule c = new ContainerValidationRule();
        c.setDocumentId("doc-1");

        assertNotEquals(a, b);
        assertFalse(a.equals(c));
        assertTrue(a.equals(a));
    }

    @Test
    void shouldThrowInHashCodeWhenDocumentIdMissing() {
        ContainerValidationRule rule = new ContainerValidationRule();
        rule.setProcessId("proc");

        assertThrows(NullPointerException.class, rule::hashCode);
    }

    @Test
    void shouldRenderToStringWithIdAndDescription() {
        ContainerValidationRule rule = new ContainerValidationRule();
        rule.setId(10);
        rule.setDescription("invoice-rule");

        assertEquals("ValidationRule {id: 10, name: invoice-rule}", rule.toString());
    }
}


