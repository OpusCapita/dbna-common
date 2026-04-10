package com.opuscapita.dbna.common.eventing;

import com.opuscapita.dbna.common.container.ContainerMessage;
import com.opuscapita.dbna.common.queue.MessageQueue;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class OcEventReporterTest {

    @Test
    void shouldSendStatusToConfiguredDestination() throws Exception {
        MessageQueue messageQueue = mock(MessageQueue.class);
        TicketReporter ticketReporter = mock(TicketReporter.class);
        OcEventReporter reporter = new OcEventReporter(messageQueue, ticketReporter);
        setPrivateField(reporter, "reportDestination", "queue.monitor");

        ContainerMessage cm = new ContainerMessage("file-1.xml");
        reporter.reportStatus(cm);

        verify(messageQueue).convertAndSend("queue.monitor", cm);
    }

    @Test
    void shouldReportTicketWhenQueueSendFails() throws Exception {
        MessageQueue messageQueue = mock(MessageQueue.class);
        TicketReporter ticketReporter = mock(TicketReporter.class);
        OcEventReporter reporter = new OcEventReporter(messageQueue, ticketReporter);
        setPrivateField(reporter, "reportDestination", "queue.monitor");

        ContainerMessage cm = new ContainerMessage("failed.xml");
        RuntimeException boom = new RuntimeException("mq down");
        doThrow(boom).when(messageQueue).convertAndSend("queue.monitor", cm);

        reporter.reportStatus(cm);

        ArgumentCaptor<String> shortDescription = ArgumentCaptor.forClass(String.class);
        verify(ticketReporter).reportWithContainerMessage(org.mockito.Mockito.eq(cm), org.mockito.Mockito.eq(boom), shortDescription.capture());
        assertEquals("OcEventReporter failed to report the status of the message: failed.xml", shortDescription.getValue());
    }

    @Test
    void shouldSwallowTicketReporterFailures() throws Exception {
        MessageQueue messageQueue = mock(MessageQueue.class);
        TicketReporter ticketReporter = mock(TicketReporter.class);
        OcEventReporter reporter = new OcEventReporter(messageQueue, ticketReporter);
        setPrivateField(reporter, "reportDestination", "queue.monitor");

        ContainerMessage cm = new ContainerMessage("failed.xml");
        RuntimeException queueFailure = new RuntimeException("mq down");
        doThrow(queueFailure).when(messageQueue).convertAndSend("queue.monitor", cm);
        doThrow(new RuntimeException("jsd down")).when(ticketReporter)
                .reportWithContainerMessage(org.mockito.Mockito.eq(cm), org.mockito.Mockito.eq(queueFailure), org.mockito.Mockito.anyString());

        assertDoesNotThrow(() -> reporter.reportStatus(cm));
    }

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}

