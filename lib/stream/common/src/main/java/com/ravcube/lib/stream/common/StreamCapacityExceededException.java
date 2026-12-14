package com.ravcube.lib.stream.common;

public final class StreamCapacityExceededException extends RuntimeException {

    public StreamCapacityExceededException(String message) {
        super(message);
    }
}
