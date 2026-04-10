package com.opuscapita.dbna.common.container;

import com.opuscapita.dbna.common.container.metadata.AccessPointInfo;
import com.opuscapita.dbna.common.container.metadata.ContainerMessageMetadata;
import com.opuscapita.dbna.common.container.state.ProcessFlow;
import com.opuscapita.dbna.common.container.state.ProcessStep;
import com.opuscapita.dbna.common.container.state.Source;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContainerMessageTest {

    @Test
    void shouldInitializeDefaults() {
        ContainerMessage message = new ContainerMessage("file.xml");

        assertEquals("file.xml", message.getFileName());
        assertEquals(Source.UNKNOWN, message.getSource());
        assertEquals(ProcessStep.UNKNOWN, message.getStep());
        assertEquals(ProcessFlow.OUT, message.getFlow());
        assertTrue(message.isOutbound());
    }

    @Test
    void shouldHandleInboundMetadataAndDynamicFields() {
        ContainerMessage message = new ContainerMessage("in.xml", Source.NETWORK, ProcessStep.INBOUND);
        ContainerMessageMetadata metadata = new ContainerMessageMetadata();
        metadata.setRecipientId("recipient-1");
        metadata.setSenderId("sender-1");
        metadata.setSendingAccessPoint("CN=ap-sender,O=Sender Org,OU=Sender Unit,C=FI");
        metadata.setReceivingAccessPoint("ap-receiver");
        metadata.setMessageId("msg-123");
        metadata.setTransmissionId("tx-456");
        message.setMetadata(metadata);
        message.setDynamicField("documentType", "invoice");

        assertTrue(message.isInbound());
        assertEquals(ProcessFlow.IN, message.getFlow());
        assertEquals("IN_INBOUND", message.getStepWithFlow());
        assertEquals("recipient-1", message.getCustomerId());
        assertEquals("invoice", message.getDynamicField("documentType"));

        AccessPointInfo apInfo = message.getApInfo();
        assertNotNull(apInfo);
        assertEquals("ap-sender", apInfo.getId());
        assertEquals("Sender Org", apInfo.getName());
        assertEquals("[file: {in.xml}, messageId: {msg-123}, transmissionId: {tx-456}]", message.toKibana());
    }

    @Test
    void shouldReturnNullCustomerAndApInfoWithoutMetadata() {
        ContainerMessage message = new ContainerMessage("out.xml", Source.A2A, ProcessStep.OUTBOUND);

        assertNull(message.getCustomerId());
        assertNull(message.getApInfo());
        assertFalse(message.isInbound());
    }
}


