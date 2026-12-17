package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.domain.KafkaDomainEvent;
import com.ravcube.jcube.lib.event.outbox.DefaultKafkaOutboxRollbackPublisher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "ravcube.event.test.publisher", havingValue = "rollback")
public class KafkaOutboxRollbackPublisher extends DefaultKafkaOutboxRollbackPublisher<KafkaDomainEvent> {
}
