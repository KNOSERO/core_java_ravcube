package com.ravcube.lib.pubsub;

/** Handles messages received from a named Pub/Sub channel. */
public interface PubSubMessageHandler {

    String channel();

    void onMessage(String message);
}
