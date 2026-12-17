package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.domain.SpringDomainEvent;
import org.springframework.stereotype.Component;

@Component
public class SpringRollbackPublisher extends DefaultRollbackPublisher<SpringDomainEvent> {
}
