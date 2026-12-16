package com.ravcube.jcube.lib.event.outbox;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** Enables the EventPublisher-backed PostgreSQL outbox implementation. */
@Configuration
@Import(EventOutboxCoreConfiguration.class)
public class EventOutboxConfiguration {
}
