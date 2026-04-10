package com.opuscapita.dbna.common.queue;

import com.opuscapita.dbna.common.container.ContainerMessage;
import com.opuscapita.dbna.common.queue.consume.ContainerMessageConsumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class QueueContractsTest {

    @Test
    void shouldExecuteMessageQueueContractImplementation() {
        MessageQueue queue = (connectionString, message) -> {
            assertEquals("q.main", connectionString);
            assertEquals("file.xml", message.getFileName());
        };

        ContainerMessage cm = new ContainerMessage("file.xml");

        assertDoesNotThrow(() -> queue.convertAndSend("q.main", cm));
    }

    @Test
    void shouldExecuteContainerMessageConsumerContractImplementation() {
        ContainerMessageConsumer consumer = cm -> cm.setDynamicField("processed", "true");
        ContainerMessage cm = new ContainerMessage("file.xml");

        assertDoesNotThrow(() -> consumer.consume(cm));
        assertEquals("true", cm.getDynamicField("processed"));
    }
}

