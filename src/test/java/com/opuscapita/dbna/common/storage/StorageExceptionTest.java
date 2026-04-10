package com.opuscapita.dbna.common.storage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class StorageExceptionTest {

    @Test
    void shouldCreateDefaultException() {
        StorageException exception = new StorageException();

        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void shouldCreateExceptionWithMessage() {
        StorageException exception = new StorageException("failed");

        assertEquals("failed", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void shouldCreateExceptionWithMessageAndCause() {
        IllegalStateException cause = new IllegalStateException("bad state");
        StorageException exception = new StorageException("failed", cause);

        assertEquals("failed", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    void shouldCreateExceptionWithCauseOnly() {
        RuntimeException cause = new RuntimeException("boom");
        StorageException exception = new StorageException(cause);

        assertEquals("java.lang.RuntimeException: boom", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}

