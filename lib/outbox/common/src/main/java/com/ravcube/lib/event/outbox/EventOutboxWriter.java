package com.ravcube.lib.event.outbox;

import com.ravcube.lib.event.DomainEvent;
import com.ravcube.lib.event.routing.EventSource;

/** Persists an event for the configured Debezium outbox connector. */
public interface EventOutboxWriter {

    void publish(DomainEvent event, EventSource source);
}
