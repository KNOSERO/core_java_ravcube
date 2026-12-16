package com.ravcube.lib.event.outbox;

import com.ravcube.lib.event.DomainEvent;
import com.ravcube.lib.event.routing.EventSource;
import com.ravcube.lib.event.publisher.AbstractKafkaOutboxPublisher;

/** Registers rollback events through EventPublisher and persists them after transaction rollback. */
public abstract class DefaultKafkaOutboxRollbackPublisher<E extends DomainEvent>
        extends AbstractKafkaOutboxPublisher<E> {

    @Override
    public final EventSource source() {
        return EventSource.KAFKA_AFTER_ROLLBACK;
    }
}
