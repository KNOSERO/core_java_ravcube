package com.ravcube.jcube.lib.idempotency;

import io.github.josipmusa.idempotency.core.IdempotencyStore;
import io.restassured.response.Response;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static com.ravcube.jcube.test.awaitility.Eventually.untilSucceeds;
import static com.ravcube.jcube.test.redis.RedisTestProfiles.TEST_REDIS_PROFILE;
import static io.restassured.RestAssured.given;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ActiveProfiles({"redis", TEST_REDIS_PROFILE})
@SpringBootTest(
        classes = IdempotencyWebTestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class IdempotencyWebIntegrationTest {

    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration RETRY_DELAY = Duration.ofMillis(250);

    @LocalServerPort
    private int port;

    @Autowired
    private IdempotencyShotController shotController;

    @Autowired
    private IdempotencyStore idempotencyStore;

    @BeforeEach
    void beforeEach() {
        shotController.reset();
    }

    @Test
    void shouldReplayFirstResponseWhenSameShotIsSentTwice() {
        assertInstanceOf(CacheStoreIdempotencyStore.class, idempotencyStore);
        String idempotencyKey = UUID.randomUUID().toString();

        String firstResponse = untilSucceeds(
                WAIT_TIMEOUT,
                RETRY_DELAY,
                () -> shot(idempotencyKey, false, Map.of("payload", "test")).then().statusCode(200).extract().asString()
        );
        var replayedResponse = shot(idempotencyKey, false, Map.of("payload", "test"));

        assertEquals(firstResponse, replayedResponse.then().statusCode(200).extract().asString());
        assertEquals("true", replayedResponse.header("Idempotent-Replayed"));
        assertEquals(1, shotController.invocations());
    }

    @Test
    void shouldExecuteAgainWhenIdempotencyKeyIsDifferent() {
        var firstResponse = untilSucceeds(
                WAIT_TIMEOUT,
                RETRY_DELAY,
                () -> shot(UUID.randomUUID().toString(), false, Map.of("payload", "test"))
        );
        var secondResponse = shot(UUID.randomUUID().toString(), false, Map.of("payload", "test"));

        assertEquals(200, firstResponse.statusCode());
        assertEquals(200, secondResponse.statusCode());
        assertEquals(2, shotController.invocations());
    }

    @Test
    void shouldRejectIdempotentEndpointWithoutIdempotencyKey() {
        int status = untilSucceeds(
                WAIT_TIMEOUT,
                RETRY_DELAY,
                () -> shot(null, false, Map.of("payload", "test")).statusCode()
        );

        assertEquals(422, status);
        assertEquals(0, shotController.invocations());
    }

    @Test
    void shouldRejectSameIdempotencyKeyWithDifferentPayload() {
        String idempotencyKey = UUID.randomUUID().toString();

        int firstStatus = untilSucceeds(
                WAIT_TIMEOUT,
                RETRY_DELAY,
                () -> shot(idempotencyKey, false, Map.of("payload", "first")).statusCode()
        );
        int secondStatus = untilSucceeds(
                WAIT_TIMEOUT,
                RETRY_DELAY,
                () -> shot(idempotencyKey, false, Map.of("payload", "second")).statusCode()
        );

        assertEquals(200, firstStatus);
        assertEquals(422, secondStatus);
        assertEquals(1, shotController.invocations());
    }

    @Test
    void shouldExecuteOnlyOnceWhenSameIdempotencyKeyIsSentConcurrently() throws Exception {
        untilSucceeds(
                WAIT_TIMEOUT,
                RETRY_DELAY,
                () -> shot(UUID.randomUUID().toString(), false, Map.of("payload", "warm-up")).statusCode()
        );
        shotController.reset();

        String idempotencyKey = UUID.randomUUID().toString();
        CountDownLatch startLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Integer> shot = () -> {
                startLatch.await();
                return shot(idempotencyKey, true, Map.of("payload", "test")).statusCode();
            };
            List<Future<Integer>> futures = List.of(executor.submit(shot), executor.submit(shot));

            startLatch.countDown();

            List<Integer> results = List.of(futures.get(0).get(), futures.get(1).get());

            assertEquals(1, results.stream().filter(status -> status == 200).count());
            assertEquals(1, results.stream().filter(status -> status == 503).count());
            assertEquals(1, shotController.invocations());
        } finally {
            executor.shutdownNow();
        }
    }

    private Response shot(String key, boolean slow, Map<String, String> payload) {
        var request = given().port(port).contentType(APPLICATION_JSON_VALUE).header("X-Test-Slow", slow).body(payload);
        if (key != null) {
            request.header("Idempotency-Key", key);
        }
        return request.post("/shots");
    }
}
