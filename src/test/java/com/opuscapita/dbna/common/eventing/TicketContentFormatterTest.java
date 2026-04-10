package com.opuscapita.dbna.common.eventing;

import com.opuscapita.dbna.common.container.ContainerMessage;
import com.opuscapita.dbna.common.container.metadata.ContainerMessageMetadata;
import com.opuscapita.dbna.common.container.state.ProcessStep;
import com.opuscapita.dbna.common.container.state.Route;
import com.opuscapita.dbna.common.container.state.Source;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketContentFormatterTest {

    @Test
    void shouldFormatContainerMessageErrorDescriptionWithDetailsAndException() {
        ContainerMessage cm = new ContainerMessage("invoice.xml", Source.NETWORK, ProcessStep.INBOUND);
        ContainerMessageMetadata metadata = new ContainerMessageMetadata();
        metadata.setRecipientId("recipient-1");
        metadata.setSenderId("sender-1");
        metadata.setTransmissionId("tx-1");
        metadata.setProtocol("AS2");
        cm.setMetadata(metadata);
        cm.setRoute(new Route(Source.A2A));
        cm.getHistory().addInfo("received");

        String description = TicketContentFormatter.getErrorDescription(cm, new IllegalStateException("boom"), "extra");

        assertTrue(description.contains("Failed to process message"));
        assertTrue(description.contains("File name: invoice.xml"));
        assertTrue(description.contains("CustomerID: recipient-1"));
        assertTrue(description.contains("Document history:"));
        assertTrue(description.contains("Additional details: extra"));
        assertTrue(description.contains("Platform exception message: boom"));
        assertTrue(description.contains("Platform exception trace:"));
        assertTrue(description.contains("Message content dumb:"));
    }

    @Test
    void shouldFormatErrorDescriptionWithoutContainerMessage() {
        String description = TicketContentFormatter.getErrorDescription("customer-1", "f.xml", null, "hint");

        assertTrue(description.contains("File name: f.xml"));
        assertTrue(description.contains("CustomerID: customer-1"));
        assertTrue(description.contains("Additional details: hint"));
    }

    @Test
    void shouldReturnNullForBlankExceptionMessage() {
        assertNull(TicketContentFormatter.exceptionMessageToString(null));
        assertNull(TicketContentFormatter.exceptionMessageToString(new RuntimeException("  ")));
        assertEquals("msg", TicketContentFormatter.exceptionMessageToString(new RuntimeException("msg")));
    }

    @Test
    void shouldRenderContainerDumpWithNullMetadataAndRoute() {
        ContainerMessage cm = new ContainerMessage("x.xml", Source.A2A, ProcessStep.OUTBOUND);

        String dump = TicketContentFormatter.containerMessageDumb(cm);

        assertTrue(dump.contains("filename: x.xml"));
        assertTrue(dump.contains("source: A2A"));
        assertTrue(dump.contains("transmissionId: null"));
        assertTrue(dump.contains("route: null"));
    }
}

