package com.ravcube.jcube.lib.event.domain;

import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.annotation.Topic;

import java.util.UUID;

@Topic("kafka.event")
public record KafkaDomainEvent(UUID id, String message) implements DomainEvent {
}
