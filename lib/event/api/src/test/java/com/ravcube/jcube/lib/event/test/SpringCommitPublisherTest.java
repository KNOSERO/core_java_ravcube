package com.ravcube.jcube.lib.event.test;

import org.junit.jupiter.api.parallel.ResourceLock;

import com.ravcube.jcube.lib.event.api.EventPublisher;
import com.ravcube.jcube.lib.event.config.TestApplication;
import com.ravcube.jcube.lib.event.listener.SpringCommitAuditListener;
import com.ravcube.jcube.lib.event.domain.SpringDomainEvent;
import com.ravcube.jcube.lib.event.listener.SpringCommitListener;
import com.ravcube.jcube.lib.event.listener.SpringRollbackListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = TestApplication.class)
@ResourceLock("event-integration-state")
class SpringCommitPublisherTest {

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private EventPublisher publisher;

    @BeforeEach
    void beforeEach() {
        SpringCommitListener.reset();
        SpringCommitAuditListener.reset();
        SpringRollbackListener.reset();
    }

    @Test
    void eventIsHandledAfterCommit() {
        SpringDomainEvent event = new SpringDomainEvent(UUID.randomUUID(), "commit");

        transactionTemplate.executeWithoutResult(status -> publisher.publish(event));

        assertEquals(1, SpringCommitListener.invocations(event.id()));
    }

    @Test
    void everyCommitListenerReceivesTheEvent() {
        SpringDomainEvent event = new SpringDomainEvent(UUID.randomUUID(), "commit-two-listeners");

        transactionTemplate.executeWithoutResult(status -> publisher.publish(event));

        assertEquals(1, SpringCommitListener.invocations(event.id()));
        assertEquals(1, SpringCommitAuditListener.invocations(event.id()));
    }

    @Test
    void eventIsNotHandledAfterRollback() {
        SpringDomainEvent event = new SpringDomainEvent(UUID.randomUUID(), "rollback");

        transactionTemplate.executeWithoutResult(status -> {
            publisher.publish(event);
            status.setRollbackOnly();
        });

        assertEquals(0, SpringCommitListener.invocations(event.id()));
    }

    @Test
    void eventIsHandledAfterTransactionCompletes() {
        SpringDomainEvent event = new SpringDomainEvent(UUID.randomUUID(), "in-progress");

        transactionTemplate.executeWithoutResult(status -> {
            publisher.publish(event);

            assertEquals(0, SpringCommitListener.invocations(event.id()));
            assertEquals(0, SpringRollbackListener.invocations(event.id()));
        });
    }
}
