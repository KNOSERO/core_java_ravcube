package com.ravcube.jcube.lib.event.test;

import org.junit.jupiter.api.parallel.ResourceLock;

import static com.ravcube.jcube.test.kafka.KafkaTestProfiles.TEST_KAFKA_PROFILE;
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ravcube.jcube.lib.event.config.OutboxTestApplication;
import com.ravcube.jcube.lib.event.api.EventPublisher;
import com.ravcube.jcube.lib.event.domain.KafkaDomainEvent;
import com.ravcube.jcube.lib.event.outbox.entity.OutboxAttemptEntity;
import com.ravcube.jcube.lib.event.outbox.repository.OutboxAttemptRepository;
import com.ravcube.jcube.test.kafka.KafkaTestMessages;
import java.time.Instant;
import java.util.UUID;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import com.ravcube.jcube.test.awaitility.Eventually;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

@ActiveProfiles({"kafka", "postgresql", TEST_KAFKA_PROFILE, TEST_POSTGRESQL_PROFILE})
@ContextConfiguration(initializers = OutboxTestApplication.class)
@SpringBootTest(classes = OutboxTestApplication.class, properties = {
        "ravcube.event.test.publisher=rollback",
        "ravcube.event.outbox.trusted-event-packages=com.ravcube.jcube.lib.event.domain",
        "ravcube.event.outbox.schema=outbox_it",
        "ravcube.event.outbox.event-table=test_event_outbox",
        "ravcube.event.outbox.attempt-table=test_event_outbox_attempt",
        "ravcube.event.outbox.recovery-interval-ms=200",
        "ravcube.event.outbox.recovery-stale-after-seconds=120",
        "spring.sql.init.mode=always",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@ResourceLock("event-integration-state")
class KafkaOutboxRollbackPublisherTest {

    private static final String EVENTS = "outbox_it.test_event_outbox";
    private static final String ATTEMPTS = "outbox_it.test_event_outbox_attempt";

    @Autowired private EventPublisher publisher;
    @Autowired private TransactionTemplate transactions;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private OutboxAttemptRepository attempts;
    @Value("${spring.kafka.bootstrap-servers}") private String bootstrapServers;

    @BeforeEach
    void beforeEach() {
        jdbc.update("delete from " + EVENTS);
        jdbc.update("delete from " + ATTEMPTS);
    }

    @Test
    void eventIsHandledAfterRollback() {
        KafkaDomainEvent event = new KafkaDomainEvent(UUID.randomUUID(), "rollback");

        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            status.setRollbackOnly();
        });

        assertEquals(1, eventCount(event));
        assertOutboxTopic(event);
        assertEquals("ROLLED_BACK", attemptStatus(event));
        assertTrue(awaitKafkaEvent(event, "kafka.event.rollback").value().contains(event.message()));
    }

    @Test
    void eventIsNotHandledAfterCommit() {
        KafkaDomainEvent event = new KafkaDomainEvent(UUID.randomUUID(), "commit");

        transactions.executeWithoutResult(status -> publisher.publish(event));

        assertEquals(0, eventCount(event));
        assertEquals("COMMITTED", attemptStatus(event));
    }

    @Test
    void eventIsHandledAfterTransactionCompletes() {
        KafkaDomainEvent event = new KafkaDomainEvent(UUID.randomUUID(), "in-progress");

        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            assertEquals(0, eventCount(event));
        });

        assertEquals(0, eventCount(event));
        assertEquals("COMMITTED", attemptStatus(event));
    }

    @Test
    void batchRollbackPublishesEveryEventOnOriginalRollbackTopic() {
        KafkaDomainEvent first = new KafkaDomainEvent(UUID.randomUUID(), "first");
        KafkaDomainEvent second = new KafkaDomainEvent(UUID.randomUUID(), "second");

        transactions.executeWithoutResult(status -> {
            publisher.publish(List.of(first, second));
            status.setRollbackOnly();
        });

        assertEquals(1, eventCount(first));
        assertEquals(1, eventCount(second));
        assertOutboxTopic(first);
        assertOutboxTopic(second);
        assertTrue(awaitKafkaEvent(first, "kafka.event.rollback").value().contains(first.message()));
        assertTrue(awaitKafkaEvent(second, "kafka.event.rollback").value().contains(second.message()));
    }

    @Test
    void recoveryPublishesAbandonedRollbackExactlyOnce() {
        KafkaDomainEvent abandoned = new KafkaDomainEvent(UUID.randomUUID(), "process-stopped-after-rollback");
        insertPendingAttempt(abandoned, true);

        Eventually.until(Duration.ofSeconds(10), Duration.ofMillis(100),
                () -> "ABORTED".equals(attemptStatus(abandoned)));

        assertEquals(1, eventCount(abandoned));
        assertEquals("ABORTED", attemptStatus(abandoned));
        assertTrue(awaitKafkaEvent(abandoned, "kafka.event.rollback").value().contains(abandoned.id().toString()));
    }

    @Test
    void recoverySkipsAttemptLockedByAnotherService() throws Exception {
        KafkaDomainEvent pending = new KafkaDomainEvent(UUID.randomUUID(), "locked-by-worker");
        insertPendingAttempt(pending, false);
        CountDownLatch locked = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        try (var executor = Executors.newSingleThreadExecutor()) {
            var lockOwner = executor.submit(() -> transactions.executeWithoutResult(status -> {
                jdbc.queryForObject("select id from " + ATTEMPTS + " where rollback_payload like ? for update",
                        UUID.class, "%" + pending.id() + "%");
                locked.countDown();
                await(release);
            }));

            assertTrue(locked.await(5, TimeUnit.SECONDS));
            try {
                List<OutboxAttemptEntity> selected = pendingAttempts();
                assertTrue(selected.isEmpty());
            } finally {
                release.countDown();
            }
            lockOwner.get(5, TimeUnit.SECONDS);
        }

        assertEquals(1, pendingAttempts().size());
    }

    @Test
    void rollbackAttemptRemainsForAuditAndUnrelatedRollbackDoesNotRepublishIt() {
        KafkaDomainEvent event = new KafkaDomainEvent(UUID.randomUUID(), "keep-attempt");

        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            status.setRollbackOnly();
        });

        assertEquals(1, attemptCount(event));
        assertEquals("ROLLED_BACK", attemptStatus(event));
        transactions.executeWithoutResult(status -> status.setRollbackOnly());
        assertEquals(1, eventCount(event));
    }

    private void assertOutboxTopic(KafkaDomainEvent event) {
        var row = jdbc.queryForMap("select aggregatetype, aggregateid, type, source from "
                + EVENTS + " where payload::text like ?", "%" + event.id() + "%");
        assertEquals("kafka.event.rollback", row.get("aggregatetype"));
        assertEquals("", row.get("aggregateid"));
        assertEquals(KafkaDomainEvent.class.getName(), row.get("type"));
        assertEquals("KAFKA_AFTER_ROLLBACK", row.get("source"));
    }

    private int eventCount(KafkaDomainEvent event) {
        return jdbc.queryForObject("select count(*) from " + EVENTS + " where payload::text like ?",
                Integer.class, "%" + event.id() + "%");
    }

    private String attemptStatus(KafkaDomainEvent event) {
        return jdbc.queryForObject("select status from " + ATTEMPTS + " where rollback_payload like ?",
                String.class, "%" + event.id() + "%");
    }

    private int attemptCount(KafkaDomainEvent event) {
        return jdbc.queryForObject("select count(*) from " + ATTEMPTS + " where rollback_payload like ?",
                Integer.class, "%" + event.id() + "%");
    }

    private void insertPendingAttempt(KafkaDomainEvent event, boolean stale) {
        String payload = "{\"id\":\"%s\",\"message\":\"abandoned\"}".formatted(event.id());
        jdbc.update("""
                insert into %s (id, status, created_at, rollback_topic, rollback_key, rollback_type, rollback_payload)
                values (?, 'PENDING', %s, ?, ?, ?, ?)
                """.formatted(ATTEMPTS, stale ? "now() - interval '3 minutes'" : "now()"),
                UUID.randomUUID(), "kafka.event.rollback", event.getKey(), KafkaDomainEvent.class.getName(), payload);
    }

    private List<OutboxAttemptEntity> pendingAttempts() {
        return transactions.execute(status -> attempts.findTop100ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(
                OutboxAttemptEntity.Status.PENDING, Instant.now().plusSeconds(1), PageRequest.of(0, 100)));
    }

    private ConsumerRecord<String, String> awaitKafkaEvent(KafkaDomainEvent event, String topic) {
        var record = KafkaTestMessages.await(bootstrapServers, topic, item -> item.value().contains(event.id().toString()));
        assertEquals(event.getKey(), record.key());
        assertEquals(KafkaDomainEvent.class.getName(), KafkaTestMessages.header(record, "__TypeId__"));
        assertEquals("KAFKA_AFTER_ROLLBACK", KafkaTestMessages.header(record, "source"));
        return record;
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Timed out waiting for the test to release a database lock");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while holding a database lock", exception);
        }
    }
}
