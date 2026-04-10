package com.opuscapita.dbna.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class DbnaExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {
        DbnaException exception = new DbnaException("boom");

        assertEquals("boom", exception.getMessage());
    }

    @Test
    void shouldCreateExceptionWithMessageAndCause() {
        IllegalStateException cause = new IllegalStateException("state");
        DbnaException exception = new DbnaException("boom", cause);

        assertEquals("boom", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    void shouldCreateExceptionWithCauseOnly() {
        IllegalArgumentException cause = new IllegalArgumentException("invalid");
        DbnaException exception = new DbnaException(cause);

        assertEquals("java.lang.IllegalArgumentException: invalid", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}

