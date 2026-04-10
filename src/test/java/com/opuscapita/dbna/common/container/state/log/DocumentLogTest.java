package com.opuscapita.dbna.common.container.state.log;

import com.opuscapita.dbna.common.container.state.ProcessStep;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentLogTest {

    @Test
    void shouldClassifyInfoAndWarningLogs() {
        DocumentLog info = new DocumentLog("info-message", DocumentLogLevel.INFO);
        DocumentLog warning = new DocumentLog("warn-message", DocumentLogLevel.WARNING);

        assertTrue(info.isInfo());
        assertFalse(info.isWarning());
        assertFalse(info.isError());

        assertTrue(warning.isWarning());
        assertFalse(warning.isInfo());
        assertFalse(warning.isError());
    }

    @Test
    void shouldClassifyErrorTypes() {
        DocumentLog processing = new DocumentLog("p", DocumentLogLevel.ERROR, DocumentErrorType.PROCESSING_ERROR);
        DocumentLog validation = new DocumentLog("v", DocumentLogLevel.ERROR, DocumentErrorType.VALIDATION_ERROR);
        DocumentLog sending = new DocumentLog("s", DocumentLogLevel.ERROR, DocumentErrorType.SENDING_ERROR);

        assertTrue(processing.isError());
        assertTrue(processing.isProcessingError());
        assertFalse(processing.isValidationError());

        assertTrue(validation.isValidationError());
        assertTrue(sending.isSendingError());
    }

    @Test
    void shouldExposeAndRenderSourceAndMessage() {
        DocumentLog log = new DocumentLog("network-timeout", DocumentLogLevel.ERROR, DocumentErrorType.SENDING_ERROR);
        log.setSource(ProcessStep.OUTBOUND);

        String asText = log.toString();

        assertEquals(ProcessStep.OUTBOUND, log.getSource());
        assertEquals("SENDING_ERROR from OUTBOUND: network-timeout", asText);
        assertTrue(log.getTime() > 0);
    }

    @Test
    void shouldStoreValidationErrorObject() {
        DocumentLog log = new DocumentLog("validation", DocumentLogLevel.ERROR, DocumentErrorType.VALIDATION_ERROR);
        DocumentValidationError error = new DocumentValidationError().withText("bad [R-1]");

        log.setValidationError(error);

        assertNotNull(log.getValidationError());
        assertEquals("R-1", log.getValidationError().getIdentifier());
    }
}

