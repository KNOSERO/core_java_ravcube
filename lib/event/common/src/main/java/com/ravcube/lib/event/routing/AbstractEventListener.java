package com.ravcube.lib.event.routing;

import com.ravcube.lib.event.DomainEvent;

public interface AbstractEventListener<E extends DomainEvent> {

    EventSource source();

    Class<E> eventType();

    void on(E event);
}
