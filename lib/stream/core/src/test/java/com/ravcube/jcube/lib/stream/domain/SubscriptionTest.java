package com.ravcube.jcube.lib.stream.domain;

import com.ravcube.jcube.lib.stream.common.StreamCapacityExceededException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubscriptionTest {

    @Test
    void subscriptionAcceptsOnlyMatchingResourceId() {
        final Subscription subscription = Subscription.create(
                "claims",
                Set.of("1", "2"),
                100
        );

        assertTrue(subscription.accepts("claims", "1"));
        assertTrue(subscription.accepts("claims", "2"));
        assertFalse(subscription.accepts("policies", "1"));
    }

    @Test
    void subscriptionRejectsEmptyIds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Subscription.create("claims", Set.of(), 10)
        );
    }

    @Test
    void subscriptionRejectsBlankIds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Subscription.create("claims", Set.of(" "), 10)
        );
    }

    @Test
    void subscriptionRejectsMoreIdsThanAllowed() {
        assertThrows(
                StreamCapacityExceededException.class,
                () -> Subscription.create("claims", Set.of("1", "2"), 1)
        );
    }
}
