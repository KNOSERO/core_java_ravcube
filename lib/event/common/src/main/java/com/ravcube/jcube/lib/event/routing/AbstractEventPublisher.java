package com.ravcube.jcube.lib.event.routing;

import com.ravcube.jcube.lib.event.DomainEvent;

public interface AbstractEventPublisher<E extends DomainEvent> {

    EventSource source();

    Class<E> eventType();

    void publish(E event);
}
