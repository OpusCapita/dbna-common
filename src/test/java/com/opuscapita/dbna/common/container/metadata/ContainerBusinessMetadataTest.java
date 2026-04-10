package com.opuscapita.dbna.common.container.metadata;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContainerBusinessMetadataTest {

    @Test
    void shouldPopulateValuesThroughConstructor() {
        ContainerBusinessMetadata metadata = new ContainerBusinessMetadata("doc-1", "2026-03-27", "13:45:00", "Sender Ltd", "Receiver Inc");

        assertEquals("doc-1", metadata.getDocumentId());
        assertEquals("2026-03-27", metadata.getIssueDate());
        assertEquals("13:45:00", metadata.getIssueTime());
        assertEquals("Sender Ltd", metadata.getSenderName());
        assertEquals("Receiver Inc", metadata.getReceiverName());
    }

    @Test
    void shouldAllowMutatingAllBusinessFields() {
        ContainerBusinessMetadata metadata = new ContainerBusinessMetadata();

        metadata.setDocumentId("doc-2");
        metadata.setIssueDate("2026-03-28");
        metadata.setIssueTime("09:00:00");
        metadata.setSenderName("A");
        metadata.setReceiverName("B");

        assertEquals("doc-2", metadata.getDocumentId());
        assertEquals("2026-03-28", metadata.getIssueDate());
        assertEquals("09:00:00", metadata.getIssueTime());
        assertEquals("A", metadata.getSenderName());
        assertEquals("B", metadata.getReceiverName());
    }
}

