package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.domain.KafkaDomainEvent;
import org.springframework.stereotype.Component;

@Component
public class KafkaCommitPublisher extends DefaultKafkaPublisher<KafkaDomainEvent> {
}
