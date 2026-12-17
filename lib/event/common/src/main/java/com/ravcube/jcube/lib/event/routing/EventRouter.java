package com.ravcube.jcube.lib.event.routing;

import com.ravcube.jcube.lib.event.DomainEvent;

import java.util.List;

public interface EventRouter {
    void on(EventSource source, DomainEvent event);

    List<String> topics(EventSource source);
}
