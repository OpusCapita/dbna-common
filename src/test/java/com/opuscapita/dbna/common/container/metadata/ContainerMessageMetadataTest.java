package com.opuscapita.dbna.common.container.metadata;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ContainerMessageMetadataTest {

    @Test
    void shouldCreateDummyMetadataWithExpectedCoreFields() {
        ContainerMessageMetadata metadata = ContainerMessageMetadata.createDummy();

        assertNotNull(metadata.getMessageId());
        assertNotNull(metadata.getTransmissionId());
        assertEquals("AS2", metadata.getProtocol());
        assertEquals("Invoice", metadata.getInstanceType());
        assertEquals("2.1", metadata.getInstanceTypeVersion());
        assertEquals(ContainerMessageMetadata.OC_AP_COMMON_NAME, metadata.getSendingAccessPoint());
        assertEquals(ContainerMessageMetadata.OC_AP_COMMON_NAME, metadata.getReceivingAccessPoint());
        assertNotNull(metadata.getTimestamp());
    }

    @Test
    void shouldStoreValidationAndBusinessMetadata() {
        ContainerMessageMetadata metadata = new ContainerMessageMetadata();
        ContainerValidationRule rule = new ContainerValidationRule();
        rule.setDocumentId("doc");
        rule.setProcessId("proc");
        ContainerBusinessMetadata businessMetadata = new ContainerBusinessMetadata("id-1", "2026-03-27", "12:00:00", "Sender", "Receiver");

        metadata.setValidationRule(rule);
        metadata.setBusinessMetadata(businessMetadata);

        assertSame(rule, metadata.getValidationRule());
        assertSame(businessMetadata, metadata.getBusinessMetadata());
        assertEquals("id-1", metadata.getBusinessMetadata().getDocumentId());
    }
}

