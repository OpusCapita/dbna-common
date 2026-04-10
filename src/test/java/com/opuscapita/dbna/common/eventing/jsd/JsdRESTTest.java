package com.opuscapita.dbna.common.eventing.jsd;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsdRESTTest {

    @Test
    void shouldThrowIOExceptionWhenUrlIsMalformed() {
        JsdConfiguration configuration = new JsdConfiguration();
        configuration.setTestValues("ht!tp://[", "u", "p");
        JsdREST jsdrest = new JsdREST(configuration);

        assertThrows(IOException.class, () -> jsdrest.insert(new JsdEntity("short", "details", "customer")));
    }

    @Test
    void shouldParseSuccessfulResponseUsingPrivateHelper() throws Exception {
        JsdConfiguration configuration = new JsdConfiguration();
        configuration.setTestValues("http://localhost", "u", "p");
        JsdREST jsdrest = new JsdREST(configuration);

        Method method = JsdREST.class.getDeclaredMethod("isSuccessfulResponse", String.class);
        method.setAccessible(true);

        boolean success = (boolean) method.invoke(jsdrest, "{\"key\":\"ABC-1\",\"id\":\"100\"}");
        boolean failure = (boolean) method.invoke(jsdrest, "{\"key\":\"ABC-1\"}");

        assertTrue(success);
        assertFalse(failure);
    }
}

