package com.ravcube.jcube.lib.stream.common.pubsub;

import java.util.Objects;

public record RefreshMessage(
        String resourceName,
        String resourceId,
        long version
) {

    public RefreshMessage {
        resourceName = requireText(resourceName, "resourceName");
        resourceId = requireText(resourceId, "resourceId");
        if (version < 0) {
            throw new IllegalArgumentException("version must not be negative");
        }
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
