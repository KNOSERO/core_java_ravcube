package com.ravcube.lib.event.routing;

public enum EventSource {
    SPRING_AFTER_COMMIT,
    SPRING_AFTER_ROLLBACK,
    KAFKA_AFTER_COMMIT,
    KAFKA_AFTER_ROLLBACK
}
