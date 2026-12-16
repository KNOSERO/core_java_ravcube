package com.ravcube.jcube.lib.event.outbox;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.routing.EventSource;

/** Persists an event for the configured Debezium outbox connector. */
public interface EventOutboxWriter {

    void publish(DomainEvent event, EventSource source);
}
