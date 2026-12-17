package com.ravcube.jcube.lib.event.publisher;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.routing.AbstractEventPublisher;
import com.ravcube.jcube.lib.event.routing.EventTypes;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

public abstract class AbstractRollbackPublisher<E extends DomainEvent>
    extends SpringPublisher<E> implements AbstractEventPublisher<E> {

    @Override
    public final Class<E> eventType() {
        return EventTypes.resolve(getClass(), AbstractEventPublisher.class);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    protected final void onTransactionAfterRollback(E event) {
        on(event);
    }

    protected abstract void on(E event);
}
