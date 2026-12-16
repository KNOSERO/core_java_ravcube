package com.ravcube.jcube.lib.event.outbox.entity;

import com.ravcube.jcube.lib.data.entity.EntityClass;
import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "ravcube_event_outbox_attempt", schema = "ravcube_outbox_schema", indexes =
        @Index(columnList = "status, created_at"))
public class OutboxAttemptEntity implements EntityClass<UUID> {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "rollback_topic", nullable = false)
    private String topic;

    @Column(name = "rollback_key", nullable = false)
    private String key;

    @Column(name = "rollback_type", nullable = false)
    private String type;

    @Column(name = "rollback_payload", nullable = false, columnDefinition = "text")
    private String payload;

    protected OutboxAttemptEntity() {
    }

    public OutboxAttemptEntity(UUID id, String topic, String key, String type, String payload) {
        this.id = id;
        this.status = Status.PENDING;
        this.createdAt = Instant.now();
        this.topic = topic;
        this.key = key;
        this.type = type;
        this.payload = payload;
    }

    public boolean isPending() {
        return status == Status.PENDING;
    }

    public void commit() {
        status = Status.COMMITTED;
    }

    public void rollback() {
        status = Status.ROLLED_BACK;
    }

    public void abort() {
        status = Status.ABORTED;
    }

    public UUID getId() { return id; }
    public String getTopic() { return topic; }
    public String getKey() { return key; }
    public String getType() { return type; }
    public String getPayload() { return payload; }

    @Override
    public void setId(UUID id) { this.id = id; }

    public enum Status { PENDING, COMMITTED, ROLLED_BACK, ABORTED }
}
