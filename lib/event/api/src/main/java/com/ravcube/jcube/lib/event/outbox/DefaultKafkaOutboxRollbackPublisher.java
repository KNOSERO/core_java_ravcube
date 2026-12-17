package com.ravcube.jcube.lib.event.outbox;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.routing.EventSource;
import com.ravcube.jcube.lib.event.publisher.AbstractKafkaOutboxPublisher;

/** Registers rollback events through EventPublisher and persists them after transaction rollback. */
public abstract class DefaultKafkaOutboxRollbackPublisher<E extends DomainEvent>
        extends AbstractKafkaOutboxPublisher<E> {

    @Override
    public final EventSource source() {
        return EventSource.KAFKA_AFTER_ROLLBACK;
    }
}
