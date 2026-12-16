package com.ravcube.jcube.lib.pubsub;

/** Handles messages received from a named Pub/Sub channel. */
public interface PubSubMessageHandler {

    String channel();

    void onMessage(String message);
}
