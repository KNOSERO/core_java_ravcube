package com.ravcube.jcube.lib.event.domain;

import com.ravcube.jcube.lib.event.DomainEvent;

import java.util.UUID;

public record SpringDomainEvent(UUID id, String message) implements DomainEvent {
}
