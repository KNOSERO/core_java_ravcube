package com.ravcube.jcube.lib.stream.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.lib.pubsub.PubSubPublisher;
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshMessage;
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshNotifier;
import com.ravcube.jcube.lib.stream.test.support.StreamApiTestApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static com.ravcube.jcube.test.awaitility.Eventually.until;
import static com.ravcube.jcube.test.redis.RedisTestProfiles.TEST_REDIS_PROFILE;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles({"stream", "stream-test", "redis", TEST_REDIS_PROFILE})
@SpringBootTest(
        classes = StreamApiTestApplication.class,
        properties = {
                "spring.application.name=stream-api-test",
                "ravcube.stream.pubsub.service-name=stream-api-test"
        },
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class StreamApiIntegrationTest {

    private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REDIS_READY_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration POLL_INTERVAL = Duration.ofMillis(100);
    private static final String SERVICE_NAME = "stream-api-test";
    private static final String REFRESH_CHANNEL = "ravcube:stream:refresh:" + SERVICE_NAME;

    @LocalServerPort
    private int port;

    @Autowired
    private RefreshNotifier refreshNotifier;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void subscriptionOpensHttpSseStream() throws Exception {
        try (SseConnection connection = openStream("/streams/claims?ids=1&ids=2")) {
            assertEquals(HttpStatus.OK.value(), connection.status());
            assertTrue(connection.contentType().startsWith("text/event-stream"));
        }
    }

    @Test
    void refreshEventReachesSubscribedSseClientThroughRedis() throws Exception {
        try (SseConnection connection = openStream("/streams/claims?ids=1")) {
            publishRefresh("claims", "1", 42);

            String event = connection.readUntil("\"version\":42");

            assertTrue(event.contains("event:refresh"));
            assertTrue(event.contains(
                    "data:{\"resourceId\":\"1\",\"version\":42}"
            ));
        }
    }

    @Test
    void refreshIsRoutedOnlyToMatchingSseClient() throws Exception {
        try (
                SseConnection subscribed = openStream("/streams/claims?ids=1");
                SseConnection other = openStream("/streams/claims?ids=2")
        ) {
            publishRefresh("claims", "1", 42);

            assertTrue(subscribed.readUntil("\"version\":42").contains("\"resourceId\":\"1\""));
            assertThrows(
                    TimeoutException.class,
                    () -> other.readUntil("\"version\":42", Duration.ofSeconds(2))
            );
        }
    }

    @Test
    void refreshFromAnotherApplicationInstanceReachesConnectedClient() throws Exception {
        try (
                SseConnection connection = openStream("/streams/claims?ids=1");
                ConfigurableApplicationContext otherInstance = startOtherInstance()
        ) {
            PubSubPublisher publisher = otherInstance.getBean(PubSubPublisher.class);
            ObjectMapper objectMapper = otherInstance.getBean(ObjectMapper.class);
            String readinessProbe = objectMapper.writeValueAsString(
                    new RefreshMessage("__probe__", "1", 0)
            );
            until(REDIS_READY_TIMEOUT, POLL_INTERVAL, () ->
                    publisher.publish(REFRESH_CHANNEL, readinessProbe) >= 2
            );

            RefreshNotifier otherNotifier = otherInstance.getBean(RefreshNotifier.class);
            TransactionTemplate otherTransaction = otherInstance.getBean(TransactionTemplate.class);
            otherTransaction.executeWithoutResult(status ->
                    otherNotifier.publish(new RefreshMessage("claims", "1", 43))
            );

            String event = connection.readUntil("\"version\":43");

            assertTrue(event.contains("event:refresh"));
            assertTrue(event.contains("\"resourceId\":\"1\""));
        }
    }

    @Test
    void rollbackDoesNotPublishRefresh() throws Exception {
        try (SseConnection connection = openStream("/streams/claims?ids=1")) {
            transactionTemplate.executeWithoutResult(status -> {
                refreshNotifier.publish(new RefreshMessage("claims", "1", 42));
                status.setRollbackOnly();
            });

            assertThrows(
                    TimeoutException.class,
                    () -> connection.readUntil("\"version\":42", Duration.ofSeconds(2))
            );
        }
    }

    @Test
    void refreshOutsideTransactionIsRejected() {
        assertThrows(
                IllegalStateException.class,
                () -> refreshNotifier.publish(new RefreshMessage("claims", "1", 42))
        );
    }

    @Test
    void invalidSubscriptionReturnsBadRequest() throws Exception {
        given()
                .baseUri("http://localhost")
                .port(port)
                .accept("text/event-stream")
                .when()
                .get("/streams/claims")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    private void publishRefresh(String resourceName, String resourceId, long version) {
        transactionTemplate.executeWithoutResult(status ->
                refreshNotifier.publish(new RefreshMessage(resourceName, resourceId, version))
        );
    }

    private SseConnection openStream(String path) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .header(HttpHeaders.ACCEPT, "text/event-stream")
                .GET()
                .build();
        HttpResponse<InputStream> response = client
                .sendAsync(request, HttpResponse.BodyHandlers.ofInputStream())
                .get(READ_TIMEOUT.toSeconds(), TimeUnit.SECONDS);

        return new SseConnection(client, response);
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private ConfigurableApplicationContext startOtherInstance() {
        return new SpringApplicationBuilder(StreamApiTestApplication.class)
                .profiles("stream", "stream-test", "redis", TEST_REDIS_PROFILE)
                .properties(
                        "spring.application.name=" + SERVICE_NAME,
                        "ravcube.stream.pubsub.service-name=" + SERVICE_NAME,
                        "server.port=0"
                )
                .run();
    }

    private static final class SseConnection implements AutoCloseable {

        private final HttpClient client;
        private final HttpResponse<InputStream> response;
        private final ExecutorService readerExecutor = Executors.newSingleThreadExecutor();

        private SseConnection(HttpClient client, HttpResponse<InputStream> response) {
            this.client = client;
            this.response = response;
        }

        private int status() {
            return response.statusCode();
        }

        private String contentType() {
            return response.headers().firstValue(HttpHeaders.CONTENT_TYPE).orElse("");
        }

        private String readUntil(String expected) throws Exception {
            return readUntil(expected, READ_TIMEOUT);
        }

        private String readUntil(String expected, Duration timeout) throws Exception {
            Future<String> read = readerExecutor.submit(() -> readUntilBlocking(expected));
            try {
                return read.get(timeout.toSeconds(), TimeUnit.SECONDS);
            } catch (TimeoutException | ExecutionException exception) {
                response.body().close();
                read.cancel(true);
                throw exception;
            }
        }

        private String readUntilBlocking(String expected) throws IOException {
            StringBuilder content = new StringBuilder();
            byte[] buffer = new byte[256];
            int read;
            while ((read = response.body().read(buffer)) >= 0) {
                content.append(new String(buffer, 0, read));
                if (content.toString().contains(expected)) {
                    return content.toString();
                }
            }
            throw new IOException("SSE stream closed before receiving: " + expected);
        }

        @Override
        public void close() throws Exception {
            try {
                response.body().close();
            } finally {
                readerExecutor.shutdownNow();
                client.close();
            }
        }
    }
}
