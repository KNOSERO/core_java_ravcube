package com.ravcube.jcube.lib.cache;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.Serializable;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.ravcube.jcube.test.awaitility.Eventually.untilAsserted;
import static com.ravcube.jcube.test.redis.RedisTestProfiles.TEST_REDIS_PROFILE;
import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles({"redis", TEST_REDIS_PROFILE})
@SpringBootTest(classes = TestApplication.class)
class RedisCacheStoreTest {

    @Autowired
    private CacheStore cacheStore;

    @Test
    void shouldStoreAndReadTypedValue() {
        // given
        String key = "cache:test:" + UUID.randomUUID();
        SamplePayload payload = new SamplePayload("alpha", 7);
        cacheStore.put(key, payload);

        // when
        Optional<SamplePayload> result = cacheStore.get(key, SamplePayload.class);

        // then
        assertTrue(result.isPresent());
        assertEquals(payload, result.get());
    }

    @Test
    void shouldExpireValueAfterTtl() {
        // given
        String key = "cache:test:" + UUID.randomUUID();
        cacheStore.put(key, "short-lived", Duration.ofMillis(300));

        // when
        untilAsserted(
                Duration.ofSeconds(3),
                Duration.ofMillis(50),
                () -> assertTrue(cacheStore.get(key, String.class).isEmpty())
        );
    }

    @Test
    void shouldDeleteValueByKey() {
        // given
        String key = "cache:test:" + UUID.randomUUID();
        cacheStore.put(key, "value");

        // when
        cacheStore.delete(key);

        // then
        assertTrue(cacheStore.get(key, String.class).isEmpty());
    }

    @Test
    void shouldPutValueOnlyWhenKeyIsAbsent() {
        // given
        String key = "cache:test:" + UUID.randomUUID();

        // when
        boolean firstPut = cacheStore.putIfAbsent(key, "first", Duration.ofMinutes(1));
        boolean secondPut = cacheStore.putIfAbsent(key, "second", Duration.ofMinutes(1));

        // then
        assertTrue(firstPut);
        assertFalse(secondPut);
        assertEquals("first", cacheStore.get(key, String.class).orElseThrow());
    }

    @Test
    void shouldReplaceValueOnlyWhenExpectedValueMatches() {
        // given
        String key = "cache:test:" + UUID.randomUUID();
        cacheStore.put(key, "first", Duration.ofMinutes(1));

        // when
        boolean rejected = cacheStore.replace(key, "other", "rejected", Duration.ofMinutes(1));
        boolean replaced = cacheStore.replace(key, "first", "second", Duration.ofMinutes(1));

        // then
        assertFalse(rejected);
        assertTrue(replaced);
        assertEquals("second", cacheStore.get(key, String.class).orElseThrow());
    }

    @Test
    void shouldRejectReplacementWhenWatchedValueChanges() throws Exception {
        String key = "cache:test:" + UUID.randomUUID();
        cacheStore.put(key, "first", Duration.ofMinutes(1));
        CountDownLatch compared = new CountDownLatch(1);
        CountDownLatch changed = new CountDownLatch(1);
        Object expected = new Object() {
            @Override
            public boolean equals(Object current) {
                compared.countDown();
                try {
                    if (!changed.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Concurrent write timed out");
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(exception);
                }
                return "first".equals(current);
            }

            @Override
            public int hashCode() {
                return 0;
            }
        };
        try (var executor = Executors.newSingleThreadExecutor()) {
            var replacement = executor.submit(() -> cacheStore.replace(key, expected, "replacement", Duration.ofMinutes(1)));
            try {
                assertTrue(compared.await(10, TimeUnit.SECONDS));
                cacheStore.put(key, "concurrent", Duration.ofMinutes(1));
            } finally {
                changed.countDown();
            }
            assertFalse(replacement.get(10, TimeUnit.SECONDS));
            assertEquals("concurrent", cacheStore.get(key, String.class).orElseThrow());
        }
    }

    private record SamplePayload(String name, int version) implements Serializable {
    }
}
