package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.routing.EventRouter;
import com.ravcube.jcube.lib.event.routing.EventSource;
import org.springframework.beans.factory.annotation.Autowired;

public class DefaultRollbackPublisher<E extends DomainEvent> extends AbstractRollbackPublisher<E> {

    private EventRouter eventRouter;

    @Override
    protected void on(E event) {
        eventRouter.on(source(), event);
    }

    @Override
    public EventSource source() {
        return EventSource.SPRING_AFTER_ROLLBACK;
    }

    @Autowired
    private void setEventRouter(EventRouter eventRouter) {
        this.eventRouter = eventRouter;
    }


}
