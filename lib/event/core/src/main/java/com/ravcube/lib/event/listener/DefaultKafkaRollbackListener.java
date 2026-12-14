package com.ravcube.lib.event.listener;

import com.ravcube.lib.event.DomainEvent;
import com.ravcube.lib.event.routing.AbstractEventListener;
import com.ravcube.lib.event.routing.EventSource;
import com.ravcube.lib.event.routing.EventTypes;

public abstract class DefaultKafkaRollbackListener<E extends DomainEvent> implements AbstractEventListener<E> {

    @Override
    public final Class<E> eventType() {
        return EventTypes.resolve(getClass(), AbstractEventListener.class);
    }

    @Override
    public final EventSource source() {
        return EventSource.KAFKA_AFTER_ROLLBACK;
    }
}
