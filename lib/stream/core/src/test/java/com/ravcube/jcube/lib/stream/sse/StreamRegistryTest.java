package com.ravcube.jcube.lib.stream.sse;

import com.ravcube.jcube.lib.stream.common.StreamCapacityExceededException;
import com.ravcube.jcube.lib.stream.domain.Refresh;
import com.ravcube.jcube.lib.stream.config.StreamProperties;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static com.ravcube.jcube.lib.stream.sse.StreamRegistryTestSupport.RecordingSseEmitter;
import static com.ravcube.jcube.lib.stream.sse.StreamRegistryTestSupport.registry;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StreamRegistryTest {

    @Test
    void subscriberReceivesUpdateForSubscribedId() {
        final RecordingSseEmitter subscriber = new RecordingSseEmitter();
        final StreamRegistry registry = registry(subscriber);

        registry.subscribe("claims", List.of("1"));
        registry.publish(new Refresh("claims", "1", 42));

        assertEquals(2, subscriber.eventCount());
    }

    @Test
    void subscriberReceivesNothingForAnotherId() {
        final RecordingSseEmitter subscriber = new RecordingSseEmitter();
        final StreamRegistry registry = registry(subscriber);

        registry.subscribe("claims", List.of("1"));
        registry.publish(new Refresh("claims", "2", 42));

        assertEquals(1, subscriber.eventCount());
    }

    @Test
    void subscriberReceivesNothingForAnotherResource() {
        final RecordingSseEmitter subscriber = new RecordingSseEmitter();
        final StreamRegistry registry = registry(subscriber);

        registry.subscribe("claims", List.of("1"));
        registry.publish(new Refresh("policies", "1", 42));

        assertEquals(1, subscriber.eventCount());
    }

    @Test
    void selectedSubscriberReceivesOnlyMatchingUpdates() {
        final RecordingSseEmitter first = new RecordingSseEmitter();
        final RecordingSseEmitter firstAndSecond = new RecordingSseEmitter();
        final RecordingSseEmitter second = new RecordingSseEmitter();
        final StreamRegistry registry = registry(first, firstAndSecond, second);

        registry.subscribe("claims", List.of("1"));
        registry.subscribe("claims", List.of("1", "2"));
        registry.subscribe("claims", List.of("2"));
        registry.publish(new Refresh("claims", "1", 42));

        assertEquals(2, first.eventCount());
        assertEquals(2, firstAndSecond.eventCount());
        assertEquals(1, second.eventCount());
    }

    @Test
    void subscriptionRequiresAnId() {
        final StreamRegistry registry = registry(new RecordingSseEmitter());

        assertThrows(
                IllegalArgumentException.class,
                () -> registry.subscribe("claims", List.of())
        );
    }

    @Test
    void completedSubscriptionReleasesCapacity() {
        final StreamProperties properties = StreamRegistryTestSupport.properties();
        properties.setMaxSubscriptions(1);
        final StreamRegistry registry = new StreamRegistry(
                properties,
                timeout -> new RecordingSseEmitter()
        );

        final SseEmitter connection = registry.subscribe("claims", List.of("1"));
        connection.complete();
        registry.publish(new Refresh("claims", "1", 42));

        assertDoesNotThrow(() -> registry.subscribe("claims", List.of("2")));
    }

    @Test
    void idAndGlobalSubscriptionLimitsUseCapacityException() {
        final StreamProperties properties = new StreamProperties();
        properties.setMaxIdsPerSubscription(1);
        properties.setMaxSubscriptions(1);
        final StreamRegistry registry = new StreamRegistry(
                properties,
                timeout -> new RecordingSseEmitter()
        );

        assertThrows(
                StreamCapacityExceededException.class,
                () -> registry.subscribe("claims", List.of("1", "2"))
        );
        registry.subscribe("claims", List.of("1"));
        assertThrows(
                StreamCapacityExceededException.class,
                () -> registry.subscribe("claims", List.of("2"))
        );
    }

    @Test
    void concurrentSubscriptionsNeverExceedConfiguredLimit() throws Exception {
        final int limit = 8;
        final int callers = 64;
        final StreamProperties properties = new StreamProperties();
        properties.setMaxSubscriptions(limit);
        final StreamRegistry registry = new StreamRegistry(
                properties,
                timeout -> new RecordingSseEmitter()
        );
        final CountDownLatch ready = new CountDownLatch(callers);
        final CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Boolean>> attempts = IntStream.range(0, callers)
                    .mapToObj(index -> executor.submit(() -> {
                        ready.countDown();
                        if (!start.await(5, TimeUnit.SECONDS)) return false;
                        try {
                            registry.subscribe("claims", List.of(Integer.toString(index)));
                            return true;
                        } catch (StreamCapacityExceededException exception) {
                            return false;
                        }
                    }))
                    .toList();

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            long accepted = 0;
            for (Future<Boolean> attempt : attempts) {
                if (attempt.get(5, TimeUnit.SECONDS)) accepted++;
            }
            assertEquals(limit, accepted);
        } finally {
            registry.destroy();
        }
    }

    @Test
    void concurrentRefreshesAreDeliveredWithoutLoss() throws Exception {
        final int callers = 16;
        final int refreshesPerCaller = 100;
        final RecordingSseEmitter subscriber = new RecordingSseEmitter();
        final StreamRegistry registry = registry(subscriber);
        registry.subscribe("claims", List.of("1"));
        final CountDownLatch ready = new CountDownLatch(callers);
        final CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<? extends Future<?>> publishers = IntStream.range(0, callers)
                    .mapToObj(ignored -> executor.submit(() -> {
                        ready.countDown();
                        if (!start.await(5, TimeUnit.SECONDS)) return null;
                        for (int version = 0; version < refreshesPerCaller; version++) {
                            registry.publish(new Refresh("claims", "1", version));
                        }
                        return null;
                    }))
                    .toList();

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            for (Future<?> publisher : publishers) publisher.get(5, TimeUnit.SECONDS);
            assertEquals(1 + callers * refreshesPerCaller, subscriber.eventCount());
        } finally {
            registry.destroy();
        }
    }

}
