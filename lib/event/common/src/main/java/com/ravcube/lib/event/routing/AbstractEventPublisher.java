package com.ravcube.lib.event.routing;

import com.ravcube.lib.event.DomainEvent;

public interface AbstractEventPublisher<E extends DomainEvent> {

    EventSource source();

    Class<E> eventType();

    void publish(E event);
}
