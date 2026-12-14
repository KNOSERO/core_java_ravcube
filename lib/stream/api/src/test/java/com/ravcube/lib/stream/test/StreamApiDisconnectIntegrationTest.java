package com.ravcube.lib.stream.test;

import com.ravcube.lib.stream.common.pubsub.RefreshMessage;
import com.ravcube.lib.stream.common.pubsub.RefreshNotifier;
import com.ravcube.lib.stream.test.support.StreamApiTestApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.ravcube.test.awaitility.Eventually.until;
import static com.ravcube.test.redis.RedisTestProfiles.TEST_REDIS_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles({"stream", "stream-test", "redis", TEST_REDIS_PROFILE})
@SpringBootTest(
        classes = StreamApiTestApplication.class,
        properties = {
                "spring.application.name=stream-api-disconnect-test",
                "ravcube.stream.pubsub.service-name=stream-api-disconnect-test",
                "ravcube.stream.max-subscriptions=1"
        },
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class StreamApiDisconnectIntegrationTest {

    @Autowired
    private RefreshNotifier refreshNotifier;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @LocalServerPort
    private int port;

    @Test
    void disconnectedClientReleasesCapacityAfterNextRefresh() throws Exception {
        try (HttpClient disconnectedClient = HttpClient.newHttpClient()) {
            HttpResponse<InputStream> disconnected = open(disconnectedClient, "/streams/claims/1");
            assertEquals(HttpStatus.OK.value(), disconnected.statusCode());
            disconnected.body().close();
        }

        transactionTemplate.executeWithoutResult(status ->
                refreshNotifier.publish(new RefreshMessage("claims", "1", 1))
        );

        try (HttpClient client = HttpClient.newHttpClient()) {
            AtomicInteger status = new AtomicInteger();
            until(Duration.ofSeconds(5), Duration.ofMillis(100), () -> {
                try {
                    status.set(streamStatus(client, "/streams/claims/2"));
                    return status.get() != HttpStatus.TOO_MANY_REQUESTS.value();
                } catch (Exception exception) {
                    throw new RuntimeException(exception);
                }
            });

            assertEquals(HttpStatus.OK.value(), status.get());
        }
    }

    private HttpResponse<InputStream> open(HttpClient client, String path) throws Exception {
        return client.sendAsync(request(path), HttpResponse.BodyHandlers.ofInputStream())
                .get(10, TimeUnit.SECONDS);
    }

    private int streamStatus(HttpClient client, String path) throws Exception {
        HttpResponse<InputStream> response = open(client, path);
        try (InputStream ignored = response.body()) {
            return response.statusCode();
        }
    }

    private HttpRequest request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header(HttpHeaders.ACCEPT, "text/event-stream")
                .GET()
                .build();
    }
}
