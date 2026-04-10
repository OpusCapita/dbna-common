package com.opuscapita.dbna.common.container;

import com.opuscapita.dbna.common.container.metadata.AccessPointInfo;
import com.opuscapita.dbna.common.container.metadata.ContainerMessageMetadata;
import com.opuscapita.dbna.common.container.state.ProcessStep;
import com.opuscapita.dbna.common.container.state.Source;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ContainerMessageBehaviorTest {

    @Test
    void shouldUseSenderIdForOutboundCustomerId() {
        ContainerMessage message = new ContainerMessage("out.xml", Source.A2A, ProcessStep.OUTBOUND);
        ContainerMessageMetadata metadata = new ContainerMessageMetadata();
        metadata.setSenderId("sender-42");
        metadata.setRecipientId("recipient-99");
        message.setMetadata(metadata);

        assertEquals("sender-42", message.getCustomerId());
    }

    @Test
    void shouldUseReceivingAccessPointForOutboundApInfo() {
        ContainerMessage message = new ContainerMessage("out.xml", Source.A2A, ProcessStep.OUTBOUND);
        ContainerMessageMetadata metadata = new ContainerMessageMetadata();
        metadata.setReceivingAccessPoint("CN=recv-ap,O=Receiver Org,OU=Receiver Unit,C=EE");
        message.setMetadata(metadata);

        AccessPointInfo apInfo = message.getApInfo();
        assertNotNull(apInfo);
        assertEquals("recv-ap", apInfo.getId());
        assertEquals("Receiver Org", apInfo.getName());
        assertEquals("Receiver Unit", apInfo.getSubject());
        assertEquals("EE", apInfo.getCountry());
    }

    @Test
    void shouldReplaceDynamicFieldsContainer() {
        ContainerMessage message = new ContainerMessage("msg.xml");
        DynamicFields replacement = new DynamicFields();
        replacement.add(new TagValue("key", "value"));

        message.setDynamicdata(replacement);

        assertSame(replacement, message.getDynamicdata());
        assertEquals("value", message.getDynamicField("key"));
    }

    @Test
    void shouldRenderKibanaViewWithPlaceholdersWhenMetadataMissing() {
        ContainerMessage message = new ContainerMessage("plain.xml");

        assertEquals("[file: {plain.xml}, messageId: {-}, transmissionId: {-}]", message.toKibana());
        assertNull(message.getCustomerId());
    }

    @Test
    void shouldUpdateStepThroughHistory() {
        ContainerMessage message = new ContainerMessage("step.xml");

        message.setStep(ProcessStep.VALIDATOR);

        assertEquals(ProcessStep.VALIDATOR, message.getStep());
        assertEquals(ProcessStep.VALIDATOR, message.getHistory().getStep());
    }
}

