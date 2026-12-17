package com.ravcube.jcube.lib.event.routing;

public enum EventSource {
    SPRING_AFTER_COMMIT(""),
    SPRING_AFTER_ROLLBACK(""),
    KAFKA_AFTER_COMMIT(".commit"),
    KAFKA_AFTER_ROLLBACK(".rollback");

    private final String suffix;

    EventSource(String suffix) {
        this.suffix = suffix;
    }

    public String formatTopic(String topic) {
        return topic + suffix;
    }
}
