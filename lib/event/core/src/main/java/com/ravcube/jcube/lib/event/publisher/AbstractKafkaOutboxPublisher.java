package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.routing.AbstractEventPublisher;
import com.ravcube.jcube.lib.event.routing.EventSource;
import com.ravcube.jcube.lib.event.outbox.EventOutboxWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;

/** Base for EventPublisher-registered publishers that persist Kafka events in the outbox. */
public abstract class AbstractKafkaOutboxPublisher<E extends DomainEvent>
        implements AbstractEventPublisher<E> {

    private EventOutboxWriter outbox;

    @Override
    public final Class<E> eventType() {
        Class<?> eventType = ResolvableType.forClass(getClass())
                .as(AbstractEventPublisher.class)
                .getGeneric(0)
                .resolve();
        if (eventType == null) {
            throw new IllegalStateException("Cannot resolve event type for " + getClass().getName());
        }
        @SuppressWarnings("unchecked")
        Class<E> resolved = (Class<E>) eventType;
        return resolved;
    }

    @Override
    public final void publish(E event) {
        outbox.publish(event, source());
    }

    @Autowired
    private void setOutbox(EventOutboxWriter outbox) {
        this.outbox = outbox;
    }

    @Override
    public abstract EventSource source();
}
