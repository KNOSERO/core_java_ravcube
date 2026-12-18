package com.ravcube.jcube.lib.event.test;

import org.junit.jupiter.api.parallel.ResourceLock;

import static com.ravcube.jcube.test.kafka.KafkaTestProfiles.TEST_KAFKA_PROFILE;
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.api.EventPublisher;
import com.ravcube.jcube.lib.event.config.OutboxTestApplication;
import com.ravcube.jcube.lib.event.domain.KafkaDomainEvent;
import com.ravcube.jcube.test.kafka.KafkaTestMessages;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import org.apache.kafka.clients.consumer.ConsumerRecord;

@ActiveProfiles({"kafka", "postgresql", TEST_KAFKA_PROFILE, TEST_POSTGRESQL_PROFILE})
@ContextConfiguration(initializers = OutboxTestApplication.class)
@SpringBootTest(classes = OutboxTestApplication.class, properties = {
        "ravcube.event.test.publisher=commit",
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
class KafkaOutboxCommitPublisherTest {

    private static final String EVENTS = "outbox_it.test_event_outbox";
    private static final String ATTEMPTS = "outbox_it.test_event_outbox_attempt";

    @Autowired private EventPublisher publisher;
    @Autowired private TransactionTemplate transactions;
    @Autowired private JdbcTemplate jdbc;
    @Value("${spring.kafka.bootstrap-servers}") private String bootstrapServers;

    @BeforeEach
    void beforeEach() {
        jdbc.update("delete from " + EVENTS);
        jdbc.update("delete from " + ATTEMPTS);
    }

    @Test
    void eventIsHandledAfterCommit() {
        KafkaDomainEvent event = new KafkaDomainEvent(UUID.randomUUID(), "commit");

        transactions.executeWithoutResult(status -> {
            jdbc.update("insert into outbox_it.business_change (id) values (?)", event.id());
            publisher.publish(event);
        });

        assertEquals(1, businessChangeCount(event));
        assertEquals(1, eventCount(event));
        assertOutboxTopic(event, "kafka.event.commit", "KAFKA_AFTER_COMMIT");
        var record = awaitKafkaEvent(event, "kafka.event.commit");
        assertTrue(record.value().contains(event.message()));
    }

    @Test
    void eventIsNotHandledAfterRollback() {
        KafkaDomainEvent event = new KafkaDomainEvent(UUID.randomUUID(), "rollback");

        transactions.executeWithoutResult(status -> {
            jdbc.update("insert into outbox_it.business_change (id) values (?)", event.id());
            publisher.publish(event);
            status.setRollbackOnly();
        });

        assertEquals(0, businessChangeCount(event));
        assertEquals(0, eventCount(event));
        assertEquals(0, jdbc.queryForObject("select count(*) from " + ATTEMPTS + " where rollback_payload like ?",
                Integer.class, "%" + event.id() + "%"));
    }

    @Test
    void eventIsHandledAfterTransactionCompletes() {
        KafkaDomainEvent event = new KafkaDomainEvent(UUID.randomUUID(), "in-progress");

        transactions.executeWithoutResult(status -> {
            publisher.publish(event);
            assertEquals(0, eventCount(event));
        });

        assertEquals(1, eventCount(event));
    }

    @Test
    void batchEventsKeepTheOriginalTopicAndPayload() {
        KafkaDomainEvent first = new KafkaDomainEvent(UUID.randomUUID(), "first");
        KafkaDomainEvent second = new KafkaDomainEvent(UUID.randomUUID(), "second");

        transactions.executeWithoutResult(status -> publisher.publish(List.of(first, second)));

        assertEquals(1, eventCount(first));
        assertEquals(1, eventCount(second));
        assertOutboxTopic(first, "kafka.event.commit", "KAFKA_AFTER_COMMIT");
        assertOutboxTopic(second, "kafka.event.commit", "KAFKA_AFTER_COMMIT");
        assertTrue(awaitKafkaEvent(first, "kafka.event.commit").value().contains(first.message()));
        assertTrue(awaitKafkaEvent(second, "kafka.event.commit").value().contains(second.message()));
    }

    @Test
    void unregisteredEventDoesNotCreateOutboxRows() {
        DomainEvent event = new UnregisteredEvent(UUID.randomUUID());

        transactions.executeWithoutResult(status -> publisher.publish(event));

        assertEquals(0, jdbc.queryForObject("select count(*) from " + EVENTS, Integer.class));
    }

    private void assertOutboxTopic(KafkaDomainEvent event, String topic, String source) {
        Map<String, Object> row = jdbc.queryForMap("select id, aggregatetype, aggregateid, type, payload::text as payload, source from "
                + EVENTS + " where payload::text like ?", "%" + event.id() + "%");
        assertNotNull(row.get("id"));
        assertEquals(topic, row.get("aggregatetype"));
        assertEquals("", row.get("aggregateid"));
        assertEquals(KafkaDomainEvent.class.getName(), row.get("type"));
        assertTrue(row.get("payload").toString().contains(event.message()));
        assertEquals(source, row.get("source"));
    }

    private int businessChangeCount(KafkaDomainEvent event) {
        return jdbc.queryForObject("select count(*) from outbox_it.business_change where id = ?",
                Integer.class, event.id());
    }

    private int eventCount(KafkaDomainEvent event) {
        return jdbc.queryForObject("select count(*) from " + EVENTS + " where payload::text like ?",
                Integer.class, "%" + event.id() + "%");
    }

    private ConsumerRecord<String, String> awaitKafkaEvent(KafkaDomainEvent event, String topic) {
        var record = KafkaTestMessages.await(bootstrapServers, topic, item -> item.value().contains(event.id().toString()));
        assertEquals(event.getKey(), record.key());
        assertEquals(KafkaDomainEvent.class.getName(), KafkaTestMessages.header(record, "__TypeId__"));
        assertEquals("KAFKA_AFTER_COMMIT", KafkaTestMessages.header(record, "source"));
        return record;
    }

    private record UnregisteredEvent(UUID id) implements DomainEvent {
    }
}
