package com.ravcube.jcube.lib.event.routing;

import com.ravcube.jcube.lib.event.DomainEvent;

public interface AbstractEventListener<E extends DomainEvent> {

    EventSource source();

    Class<E> eventType();

    void on(E event);
}
