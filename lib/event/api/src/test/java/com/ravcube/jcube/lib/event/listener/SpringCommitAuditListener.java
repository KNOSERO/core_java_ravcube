package com.ravcube.jcube.lib.event.listener;

import com.ravcube.jcube.lib.event.domain.SpringDomainEvent;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SpringCommitAuditListener extends DefaultCommitListener<SpringDomainEvent> {

    private static final EventInvocationTracker<SpringDomainEvent, UUID> LEDGER = EventInvocationTracker.of(SpringDomainEvent::id);

    @Override
    public void on(SpringDomainEvent event) {
        LEDGER.register(event);
    }

    public static void reset() {
        LEDGER.reset();
    }

    public static int invocations(UUID eventId) {
        return LEDGER.invocations(eventId);
    }
}
