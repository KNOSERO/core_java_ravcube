package com.ravcube.jcube.lib.event.kafka;

import com.ravcube.jcube.lib.event.routing.EventSource;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("kafka")
public class RollbackKafkaListener extends DefaultKafkaListener {

    @Override
    protected EventSource typed() {
        return EventSource.KAFKA_AFTER_ROLLBACK;
    }
}
