package com.ravcube.jcube.lib.event.api;

import com.ravcube.jcube.lib.event.DomainEvent;

import java.util.List;

public interface EventPublisher {

    void publish(DomainEvent event);

    void publish(List<? extends DomainEvent> events);
}
