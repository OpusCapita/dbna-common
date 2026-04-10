package com.opuscapita.dbna.common.container.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RouteTest {

    @Test
    void shouldInitializeAndIncrementRetryCounter() {
        Route route = new Route(Source.NETWORK);

        assertEquals(Source.NETWORK, route.getDestination());
        assertEquals(0, route.getRetryCount());
        assertEquals(1, route.incrementAndGetRetryCount());
        assertEquals(2, route.incrementAndGetRetryCount());
    }

    @Test
    void shouldAllowSettingDestinationAndRetryCount() {
        Route route = new Route();
        route.setDestination(Source.A2A);
        route.setRetryCount(5);

        assertEquals(Source.A2A, route.getDestination());
        assertEquals(5, route.getRetryCount());
        assertEquals("A2A [5]", route.toString());
    }
}

