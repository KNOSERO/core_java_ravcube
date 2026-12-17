package com.ravcube.jcube.lib.stream.common.pubsub;

/** Publishes a resource refresh signal to every Stream instance. */
public interface RefreshNotifier {

    void publish(RefreshMessage message);
}
