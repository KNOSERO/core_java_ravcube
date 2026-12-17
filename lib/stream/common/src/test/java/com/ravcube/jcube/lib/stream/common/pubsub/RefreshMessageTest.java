package com.ravcube.jcube.lib.stream.common.pubsub;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RefreshMessageTest {

    @Test
    void messageContainsResourceAndVersion() {
        final RefreshMessage message =
                new RefreshMessage("claims", "1", 42);

        assertEquals("claims", message.resourceName());
        assertEquals("1", message.resourceId());
        assertEquals(42, message.version());
    }

    @Test
    void messageRejectsBlankResourceName() {
        assertThrows(IllegalArgumentException.class, () -> new RefreshMessage(" ", "1", 1));
    }

    @Test
    void messageRejectsBlankResourceId() {
        assertThrows(IllegalArgumentException.class, () -> new RefreshMessage("claims", " ", 1));
    }

    @Test
    void messageRejectsNegativeVersion() {
        assertThrows(IllegalArgumentException.class, () -> new RefreshMessage("claims", "1", -1));
    }
}
