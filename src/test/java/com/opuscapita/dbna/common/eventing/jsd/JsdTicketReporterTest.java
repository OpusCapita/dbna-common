package com.opuscapita.dbna.common.eventing.jsd;

import com.opuscapita.dbna.common.container.ContainerMessage;
import com.opuscapita.dbna.common.container.state.ProcessStep;
import com.opuscapita.dbna.common.container.state.Source;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class JsdTicketReporterTest {

    @Test
    void shouldCreateTicketFromContainerMessage() throws Exception {
        Jsd jsd = mock(Jsd.class);
        JsdTicketReporter reporter = new JsdTicketReporter(jsd);
        ContainerMessage cm = new ContainerMessage("invoice.xml", Source.NETWORK, ProcessStep.INBOUND);
        cm.setDynamicField("x", "y");

        reporter.reportWithContainerMessage(cm, new RuntimeException("boom"), "short");

        ArgumentCaptor<JsdEntity> captor = ArgumentCaptor.forClass(JsdEntity.class);
        verify(jsd).insert(captor.capture());
        JsdEntity sent = captor.getValue();
        assertTrue(sent.getAsJSON().contains("\"summary\": \"short\""));
        assertTrue(sent.getAsJSON().contains("\"description\""));
    }

    @Test
    void shouldNormalizeMissingFieldsWhenReportingWithoutContainerMessage() throws Exception {
        Jsd jsd = mock(Jsd.class);
        JsdTicketReporter reporter = new JsdTicketReporter(jsd);

        reporter.reportWithoutContainerMessage(" ", null, new RuntimeException("boom"), "short", "details");

        ArgumentCaptor<JsdEntity> captor = ArgumentCaptor.forClass(JsdEntity.class);
        verify(jsd).insert(captor.capture());
        String payload = captor.getValue().getAsJSON();
        assertTrue(payload.contains("\"summary\": \"short\""));
    }

    @Test
    void shouldSwallowJsdInsertFailures() throws Exception {
        Jsd jsd = mock(Jsd.class);
        doThrow(new RuntimeException("down")).when(jsd).insert(org.mockito.Mockito.any(JsdEntity.class));
        JsdTicketReporter reporter = new JsdTicketReporter(jsd);

        assertDoesNotThrow(() -> reporter.reportWithoutContainerMessage("c1", "f1", null, "short"));
    }
}

