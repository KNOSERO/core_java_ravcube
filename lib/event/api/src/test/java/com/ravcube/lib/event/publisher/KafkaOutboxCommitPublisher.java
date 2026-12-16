package com.ravcube.lib.event.publisher;

import com.ravcube.lib.event.domain.KafkaDomainEvent;
import com.ravcube.lib.event.outbox.DefaultKafkaOutboxCommitPublisher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "ravcube.event.test.publisher", havingValue = "commit")
public class KafkaOutboxCommitPublisher extends DefaultKafkaOutboxCommitPublisher<KafkaDomainEvent> {
}
