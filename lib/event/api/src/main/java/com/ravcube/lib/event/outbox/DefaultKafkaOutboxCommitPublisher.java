package com.ravcube.lib.event.outbox;

import com.ravcube.lib.event.DomainEvent;
import com.ravcube.lib.event.routing.EventSource;
import com.ravcube.lib.event.publisher.AbstractKafkaOutboxPublisher;

/** Registers Kafka commit events through EventPublisher and stores them transactionally. */
public abstract class DefaultKafkaOutboxCommitPublisher<E extends DomainEvent>
        extends AbstractKafkaOutboxPublisher<E> {

    @Override
    public final EventSource source() {
        return EventSource.KAFKA_AFTER_COMMIT;
    }
}
