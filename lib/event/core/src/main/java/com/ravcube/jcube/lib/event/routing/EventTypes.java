package com.ravcube.jcube.lib.event.routing;

import org.springframework.core.ResolvableType;

public final class EventTypes {

    private EventTypes() {
    }

    @SuppressWarnings("unchecked")
    public static <E> Class<E> resolve(Class<?> implementation, Class<?> contract) {
        Class<?> eventType = ResolvableType.forClass(implementation)
                .as(contract)
                .getGeneric(0)
                .resolve();
        if (eventType == null) {
            throw new IllegalStateException("Cannot resolve event type for " + implementation.getName());
        }
        return (Class<E>) eventType;
    }
}
