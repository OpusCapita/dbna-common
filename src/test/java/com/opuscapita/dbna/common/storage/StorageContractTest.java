package com.opuscapita.dbna.common.storage;

import org.junit.jupiter.api.Test;
import org.springframework.retry.annotation.Retryable;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StorageContractTest {

    @Test
    void shouldReadWriteMoveAndDeleteFiles() throws Exception {
        Storage storage = new InMemoryStorage();

        String path = storage.put(stream("hello"), "/in/", "a.txt");
        assertEquals("/in/a.txt", path);
        assertTrue(storage.exists(path));
        assertEquals(5L, storage.size(path));

        storage.update(stream("updated"), path);
        assertArrayEquals("updated".getBytes(StandardCharsets.UTF_8), storage.get(path).readAllBytes());

        String moved = storage.move(path, "/out/");
        assertEquals("/out/a.txt", moved);
        assertFalse(storage.exists(path));
        assertTrue(storage.exists(moved));

        List<String> listed = storage.list("/out/");
        assertEquals(1, listed.size());
        assertEquals("/out/a.txt", listed.get(0));

        storage.remove(moved);
        assertFalse(storage.exists(moved));
        assertEquals(0L, storage.size(moved));
    }

    @Test
    void shouldThrowStorageExceptionForMissingPaths() {
        Storage storage = new InMemoryStorage();

        assertThrows(StorageException.class, () -> storage.get("/missing.txt"));
        assertThrows(StorageException.class, () -> storage.update(stream("x"), "/missing.txt"));
        assertThrows(StorageException.class, () -> storage.move("/missing.txt", "/out/"));
    }

    @Test
    void shouldDeclareRetryableAnnotationsOnKeyOperations() throws Exception {
        Retryable getRetryable = Storage.class.getMethod("get", String.class).getAnnotation(Retryable.class);
        Retryable putRetryable = Storage.class.getMethod("put", InputStream.class, String.class, String.class).getAnnotation(Retryable.class);
        Retryable moveRetryable = Storage.class.getMethod("move", String.class, String.class).getAnnotation(Retryable.class);

        assertNotNull(getRetryable);
        assertNotNull(putRetryable);
        assertNotNull(moveRetryable);

        assertEquals(5, getRetryable.maxAttempts());
        assertEquals(3000L, getRetryable.backoff().delay());
        assertEquals(5, putRetryable.maxAttempts());
        assertEquals(3000L, putRetryable.backoff().delay());
        assertEquals(5, moveRetryable.maxAttempts());
        assertEquals(3000L, moveRetryable.backoff().delay());
    }

    private static InputStream stream(String value) {
        return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Tiny in-memory test implementation to validate the Storage interface contract.
     */
    private static class InMemoryStorage implements Storage {
        private final Map<String, byte[]> files = new LinkedHashMap<>();

        @Override
        public InputStream get(String path) throws StorageException {
            byte[] bytes = files.get(path);
            if (bytes == null) {
                throw new StorageException("missing: " + path);
            }
            return new ByteArrayInputStream(bytes);
        }

        @Override
        public Long size(String path) {
            byte[] bytes = files.get(path);
            return bytes == null ? 0L : (long) bytes.length;
        }

        @Override
        public List<String> list(String folder) {
            List<String> result = new ArrayList<>();
            for (String path : files.keySet()) {
                if (path.startsWith(folder)) {
                    result.add(path);
                }
            }
            return result;
        }

        @Override
        public void update(InputStream content, String path) throws StorageException {
            if (!files.containsKey(path)) {
                throw new StorageException("missing: " + path);
            }
            try {
                files.put(path, content.readAllBytes());
            } catch (Exception e) {
                throw new StorageException(e);
            }
        }

        @Override
        public String put(InputStream content, String folder, String filename) throws StorageException {
            String path = folder + filename;
            try {
                files.put(path, content.readAllBytes());
            } catch (Exception e) {
                throw new StorageException(e);
            }
            return path;
        }

        @Override
        public String move(String path, String folder) throws StorageException {
            byte[] bytes = files.remove(path);
            if (bytes == null) {
                throw new StorageException("missing: " + path);
            }
            String destination = folder + path.substring(path.lastIndexOf('/') + 1);
            files.put(destination, bytes);
            return destination;
        }

        @Override
        public void remove(String path) {
            files.remove(path);
        }

        @Override
        public boolean exists(String path) {
            return files.containsKey(path);
        }
    }
}

