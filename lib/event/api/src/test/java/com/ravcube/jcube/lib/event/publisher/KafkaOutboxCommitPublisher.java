package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.domain.KafkaDomainEvent;
import com.ravcube.jcube.lib.event.outbox.DefaultKafkaOutboxCommitPublisher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "ravcube.event.test.publisher", havingValue = "commit")
public class KafkaOutboxCommitPublisher extends DefaultKafkaOutboxCommitPublisher<KafkaDomainEvent> {
}
