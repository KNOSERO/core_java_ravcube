package com.ravcube.jcube.lib.stream.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamPropertiesTest {

    @Test
    void defaultsMatchStreamProfile() {
        final StreamProperties properties = new StreamProperties();

        assertEquals(Duration.ofMinutes(30), properties.timeout());
        assertEquals(100, properties.maxIdsPerSubscription());
        assertEquals(1_000, properties.maxSubscriptions());
    }

    @Test
    void configuredValuesAreKept() {
        final StreamProperties properties = new StreamProperties();
        properties.setTimeout(Duration.ofMinutes(10));
        properties.setMaxIdsPerSubscription(10);
        properties.setMaxSubscriptions(20);

        assertEquals(Duration.ofMinutes(10), properties.timeout());
        assertEquals(10, properties.maxIdsPerSubscription());
        assertEquals(20, properties.maxSubscriptions());
    }
}
