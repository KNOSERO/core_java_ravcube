package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.routing.EventSource;
import com.ravcube.jcube.lib.event.kafka.KafkaPublishSupport;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Duration;
import java.util.Objects;

/**
 * Publishes directly to Kafka after database commit. A process failure between the commit and the
 * Kafka acknowledgement can lose the event. Use {@code DefaultOutboxKafkaPublisher} from
 * {@code lib:outbox} for durable delivery through EventPublisher.
 *
 * @deprecated Direct Kafka publishing is not crash-safe; use {@code DefaultOutboxKafkaPublisher}.
 */
@Deprecated(forRemoval = false)
public class DefaultKafkaPublisher<E extends DomainEvent> extends AbstractCommitPublisher<E> {

    private KafkaPublishSupport<E> kafkaPublisher;

    @Override
    protected void on(E event) {
        publishToKafka(event, baseTopic(event));
    }

    protected final void publishToKafka(E event, String baseTopic) {
        publishToKafka(event, baseTopic, 1);
    }

    protected final void publishToKafka(E event, String baseTopic, int maxAttempts) {
        kafkaPublisher().publish(event, baseTopic, maxAttempts);
    }

    protected final void publishToKafka(
            E event,
            String baseTopic,
            int maxAttempts,
            Duration retryBackoff,
            Runnable onExhausted
    ) {
        kafkaPublisher().publish(
                event,
                baseTopic,
                maxAttempts,
                retryBackoff,
                onExhausted
        );
    }

    protected final KafkaPublishSupport<E> kafkaPublisher() {
        return Objects.requireNonNull(kafkaPublisher, "kafkaPublisher must not be null");
    }

    protected String baseTopic(E event) {
        return DomainEvent.getTopic(event.getClass());
    }

    @Override
    public EventSource source() {
        return EventSource.KAFKA_AFTER_COMMIT;
    }

    @Autowired
    private void setKafkaTemplate(
            KafkaTemplate<String, E> kafkaTemplate,
            LoggerFactory loggerFactory
    ) {
        this.kafkaPublisher = new KafkaPublishSupport<>(
                kafkaTemplate,
                source(),
                loggerFactory.getLogger(getClass())
        );
    }
}
