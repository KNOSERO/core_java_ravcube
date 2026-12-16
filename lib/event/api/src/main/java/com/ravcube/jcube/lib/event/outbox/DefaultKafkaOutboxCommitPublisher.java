package com.ravcube.jcube.lib.event.outbox;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.routing.EventSource;
import com.ravcube.jcube.lib.event.publisher.AbstractKafkaOutboxPublisher;

/** Registers Kafka commit events through EventPublisher and stores them transactionally. */
public abstract class DefaultKafkaOutboxCommitPublisher<E extends DomainEvent>
        extends AbstractKafkaOutboxPublisher<E> {

    @Override
    public final EventSource source() {
        return EventSource.KAFKA_AFTER_COMMIT;
    }
}
