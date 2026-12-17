package com.ravcube.jcube.lib.event.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.outbox.entity.OutboxAttemptEntity;
import com.ravcube.jcube.lib.event.outbox.entity.OutboxAttemptEntity.Status;
import com.ravcube.jcube.lib.event.outbox.entity.OutboxEventEntity;
import com.ravcube.jcube.lib.event.outbox.repository.OutboxAttemptRepository;
import com.ravcube.jcube.lib.event.outbox.repository.OutboxEventRepository;
import com.ravcube.jcube.lib.event.routing.EventSource;
import com.ravcube.jcube.lib.logger.Logger;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

final class JpaEventOutboxWriter implements EventOutboxWriter {

    private final OutboxEventRepository outboxEvents;
    private final OutboxAttemptRepository attempts;
    private final ObjectMapper objectMapper;
    private final Logger logger;
    private final Set<String> trustedPackages;
    private final TransactionTemplate independentTransaction;

    JpaEventOutboxWriter(OutboxEventRepository outboxEvents, OutboxAttemptRepository attempts,
                         ObjectMapper objectMapper, PlatformTransactionManager transactionManager,
                         List<String> trustedPackages, Logger logger) {
        this.outboxEvents = Objects.requireNonNull(outboxEvents);
        this.attempts = Objects.requireNonNull(attempts);
        this.objectMapper = Objects.requireNonNull(objectMapper);
        this.logger = Objects.requireNonNull(logger);
        this.trustedPackages = trustedPackages.stream().map(String::trim).filter(name -> !name.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        if (this.trustedPackages.isEmpty() || this.trustedPackages.contains("*")) {
            throw new IllegalArgumentException("Configure explicit ravcube.event.outbox.trusted-event-packages");
        }
        independentTransaction = new TransactionTemplate(transactionManager);
        independentTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void publish(DomainEvent event, EventSource source) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("Kafka outbox publishers require an active transaction");
        }
        if (source != EventSource.KAFKA_AFTER_COMMIT && source != EventSource.KAFKA_AFTER_ROLLBACK) {
            throw new IllegalArgumentException("Unsupported outbox event source: " + source);
        }
        SerializedEvent serialized = serialize(event, source);
        if (source == EventSource.KAFKA_AFTER_ROLLBACK) {
            registerRollback(serialized);
        } else {
            saveOutbox(UUID.randomUUID(), serialized, source);
        }
    }

    int recoverAbandoned(int batchSize, long staleAfterSeconds) {
        return independentTransaction.execute(status -> {
            Instant cutoff = Instant.now().minusSeconds(staleAfterSeconds);
            List<OutboxAttemptEntity> pending = attempts.findTop100ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(
                    Status.PENDING, cutoff, PageRequest.of(0, Math.min(batchSize, 100)));
            pending.forEach(attempt -> {
                attempt.abort();
                saveOutbox(attempt.getId(), new SerializedEvent(attempt.getTopic(), attempt.getKey(),
                        attempt.getType(), attempt.getPayload()), EventSource.KAFKA_AFTER_ROLLBACK);
            });
            return pending.size();
        });
    }

    private void registerRollback(SerializedEvent event) {
        UUID id = UUID.randomUUID();
        independentTransaction.executeWithoutResult(status -> attempts.saveAndFlush(
                new OutboxAttemptEntity(id, event.topic(), event.key(), event.type(), event.payload())));
        attempts.findLockedById(id).orElseThrow(() -> new IllegalStateException("Outbox attempt disappeared: " + id));

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void beforeCommit(boolean readOnly) {
                OutboxAttemptEntity attempt = attempts.findLockedById(id)
                        .orElseThrow(() -> new IllegalStateException("Outbox attempt disappeared: " + id));
                if (!attempt.isPending()) {
                    throw new IllegalStateException("Outbox attempt is no longer pending: " + id);
                }
                attempt.commit();
            }

            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    completeRollback(id, event);
                }
            }
        });
    }

    private void completeRollback(UUID id, SerializedEvent event) {
        try {
            independentTransaction.executeWithoutResult(status -> attempts.findLockedById(id).ifPresent(attempt -> {
                if (attempt.isPending()) {
                    attempt.rollback();
                    saveOutbox(id, event, EventSource.KAFKA_AFTER_ROLLBACK);
                }
            }));
        } catch (RuntimeException failure) {
            logger.error("Failed to persist rollback event {}; recovery will retry", failure, id);
        }
    }

    private void saveOutbox(UUID id, SerializedEvent event, EventSource source) {
        outboxEvents.save(new OutboxEventEntity(id, event.topic(), event.key(), event.type(), event.payload(), source.name()));
    }

    private SerializedEvent serialize(DomainEvent event, EventSource source) {
        DomainEvent payload = Objects.requireNonNull(event, "event must not be null");
        Objects.requireNonNull(source, "source must not be null");
        String type = payload.getClass().getName();
        if (!trustedPackages.stream().anyMatch(name -> type.equals(name) || type.startsWith(name + "."))) {
            throw new IllegalArgumentException("Outbox event type is outside trusted packages: " + type);
        }
        try {
            return new SerializedEvent(source.formatTopic(DomainEvent.getTopic(payload.getClass())),
                    Objects.requireNonNull(payload.getKey(), "event key must not be null"), type,
                    objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Cannot serialize outbox event " + type, exception);
        }
    }

    private record SerializedEvent(String topic, String key, String type, String payload) {
    }
}
