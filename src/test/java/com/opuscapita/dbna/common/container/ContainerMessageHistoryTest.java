package com.opuscapita.dbna.common.container;

import com.opuscapita.dbna.common.container.state.ProcessStep;
import com.opuscapita.dbna.common.container.state.log.DocumentErrorType;
import com.opuscapita.dbna.common.container.state.log.DocumentLog;
import com.opuscapita.dbna.common.container.state.log.DocumentLogLevel;
import com.opuscapita.dbna.common.container.state.log.DocumentValidationError;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContainerMessageHistoryTest {

    @Test
    void shouldClassifyAndFilterLogs() {
        ContainerMessageHistory history = new ContainerMessageHistory(ProcessStep.PROCESSOR);

        history.addInfo("i1");
        history.addWarning("w1");
        history.addError("e1");
        history.addSendingError("se1");
        history.addValidationError("ve1");

        assertTrue(history.hasError());
        assertEquals(5, history.getLogs().size());
        assertEquals(3, history.getErrors().size());
        assertEquals(1, history.getWarnings().size());
        assertEquals(1, history.getValidationErrors().size());
        assertEquals(0, history.getValidationWarnings().size());
    }

    @Test
    void shouldAttachValidationErrorObjectToValidationLog() {
        ContainerMessageHistory history = new ContainerMessageHistory(ProcessStep.VALIDATOR);
        DocumentValidationError validationError = new DocumentValidationError()
                .withTest("XPath")
                .withText("problem [RULE-42]");

        history.addValidationError(validationError);
        history.addValidationWarning(validationError);

        List<DocumentLog> errors = history.getValidationErrors();
        List<DocumentLog> warnings = history.getValidationWarnings();

        assertEquals(1, errors.size());
        assertEquals(1, warnings.size());
        assertSame(validationError, errors.get(0).getValidationError());
        assertSame(validationError, warnings.get(0).getValidationError());
        assertEquals(DocumentErrorType.VALIDATION_ERROR, errors.get(0).getErrorType());
        assertEquals(DocumentLogLevel.WARNING, warnings.get(0).getLevel());
    }

    @Test
    void shouldReturnLastLogByLevel() {
        ContainerMessageHistory history = new ContainerMessageHistory(ProcessStep.NETWORK);
        history.addInfo("first-info");
        history.addWarning("warn");
        history.addInfo("last-info");
        history.addError("last-error");

        assertEquals("last-error", history.getLastErrorLog().getMessage());
        assertEquals("last-info", history.getLastInfoLog().getMessage());
        assertEquals("last-error", history.getLastLog().getMessage());
        assertNull(history.getLastLog(DocumentLogLevel.WARNING).getValidationError());
    }

    @Test
    void shouldSetSourceFromCurrentStepWhenAddingLogs() {
        ContainerMessageHistory history = new ContainerMessageHistory(ProcessStep.INBOUND);

        history.addInfo("initial");
        history.setStep(ProcessStep.OUTBOUND);
        history.addError("after-step-change");

        assertEquals(ProcessStep.INBOUND, history.getLogs().get(0).getSource());
        assertEquals(ProcessStep.OUTBOUND, history.getLogs().get(1).getSource());
    }

    @Test
    void shouldHandleEmptyHistoryQueries() {
        ContainerMessageHistory history = new ContainerMessageHistory(ProcessStep.UNKNOWN);

        assertFalse(history.hasError());
        assertTrue(history.getErrors().isEmpty());
        assertNull(history.getLastLog());
        assertNull(history.getLastInfoLog());
        assertNull(history.getLastErrorLog());

        DocumentLog customLog = new DocumentLog("custom", DocumentLogLevel.INFO);
        history.addLog(customLog);
        assertNotNull(history.getLastLog());
    }
}

