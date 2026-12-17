package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.routing.EventSource;
import com.ravcube.jcube.lib.event.kafka.KafkaPublishSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Objects;

/**
 * Publishes directly to Kafka after rollback. A process failure before the Kafka send can lose the
 * rollback notification. Use {@code DefaultOutboxKafkaRollbackPublisher} from
 * {@code lib:outbox}; it persists rollback events and recovers pending attempts after a crash.
 *
 * @deprecated Direct Kafka publishing is not crash-safe; use {@code DefaultOutboxKafkaRollbackPublisher}.
 */
@Deprecated(forRemoval = false)
public class DefaultKafkaRollbackPublisher<E extends DomainEvent> extends AbstractRollbackPublisher<E> {

    private KafkaPublishSupport<E> kafkaPublisher;

    @Override
    protected void on(E event) {
        Objects.requireNonNull(kafkaPublisher, "kafkaPublisher must not be null").publish(event);
    }

    @Override
    public EventSource source() {
        return EventSource.KAFKA_AFTER_ROLLBACK;
    }

    @Autowired
    private void setKafkaTemplate(KafkaTemplate<String, E> kafkaTemplate) {
        this.kafkaPublisher = new KafkaPublishSupport<>(kafkaTemplate, source());
    }
}
