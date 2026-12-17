package com.ravcube.jcube.lib.pubsub;

/** Publishes a string message to a named Pub/Sub channel. */
public interface PubSubPublisher {

    /**
     * Publishes a message and returns the number of active subscribers notified.
     */
    long publish(String channel, String message);
}
