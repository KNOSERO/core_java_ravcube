package com.ravcube.jcube.lib.stream.sse;

import com.ravcube.jcube.lib.stream.config.StreamProperties;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter.SseEventBuilder;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;

public final class StreamRegistryTestSupport {

    private StreamRegistryTestSupport() {
    }

    public static StreamProperties properties() {
        StreamProperties properties = new StreamProperties();
        properties.setTimeout(Duration.ofMinutes(10));
        return properties;
    }

    public static StreamRegistry registry(RecordingSseEmitter... emitters) {
        final Deque<SseEmitter> availableEmitters = new ArrayDeque<>(Arrays.asList(emitters));
        return new StreamRegistry(
                properties(),
                timeout -> availableEmitters.removeFirst()
        );
    }

    public static final class RecordingSseEmitter extends SseEmitter {

        private final AtomicInteger eventCount = new AtomicInteger();
        private Runnable completionCallback = () -> { };

        public int eventCount() {
            return eventCount.get();
        }

        @Override
        public void onCompletion(Runnable callback) {
            completionCallback = callback;
        }

        @Override
        public void complete() {
            super.complete();
            completionCallback.run();
        }

        @Override
        public void send(SseEventBuilder builder) throws IOException {
            eventCount.incrementAndGet();
        }
    }
}
