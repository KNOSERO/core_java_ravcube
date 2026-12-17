package com.ravcube.jcube.lib.stream.test;

import com.ravcube.jcube.lib.stream.common.pubsub.RefreshMessage;
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshNotifier;
import com.ravcube.jcube.lib.stream.test.support.StreamApiTestApplication;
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

import static com.ravcube.jcube.test.awaitility.Eventually.until;
import static com.ravcube.jcube.test.redis.RedisTestProfiles.TEST_REDIS_PROFILE;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles({"stream", "stream-test", "redis", TEST_REDIS_PROFILE})
@SpringBootTest(
        classes = StreamApiTestApplication.class,
        properties = {
                "spring.application.name=stream-api-capacity-test",
                "ravcube.stream.pubsub.service-name=stream-api-capacity-test",
                "ravcube.stream.max-ids-per-subscription=1",
                "ravcube.stream.max-subscriptions=1"
        },
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class StreamApiCapacityIntegrationTest {

    @Autowired
    private RefreshNotifier refreshNotifier;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @LocalServerPort
    private int port;

    @Test
    void subscriptionOverTheGlobalLimitReturnsTooManyRequests() throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest firstRequest = request("/streams/claims/1");

            HttpResponse<InputStream> first = client
                    .sendAsync(firstRequest, HttpResponse.BodyHandlers.ofInputStream())
                    .get(10, TimeUnit.SECONDS);
            assertEquals(HttpStatus.OK.value(), first.statusCode());
            try (InputStream ignored = first.body()) {
                given()
                        .baseUri("http://localhost")
                        .port(port)
                        .accept("text/event-stream")
                        .queryParam("ids", "1", "2")
                        .when()
                        .get("/streams/claims")
                        .then()
                        .statusCode(HttpStatus.TOO_MANY_REQUESTS.value());

                given()
                        .baseUri("http://localhost")
                        .port(port)
                        .accept("text/event-stream")
                        .when()
                        .get("/streams/claims/2")
                        .then()
                        .statusCode(HttpStatus.TOO_MANY_REQUESTS.value());
            }
        }

        try (HttpClient probeClient = HttpClient.newHttpClient()) {
            until(Duration.ofSeconds(5), Duration.ofMillis(100), () -> {
                try {
                    transactionTemplate.executeWithoutResult(status ->
                            refreshNotifier.publish(new RefreshMessage("claims", "1", 1))
                    );
                    return streamStatus(probeClient, "/streams/claims/2")
                            == HttpStatus.OK.value();
                } catch (Exception exception) {
                    throw new RuntimeException(exception);
                }
            });
        }
    }

    private int streamStatus(HttpClient client, String path) throws Exception {
        HttpResponse<InputStream> response = client.sendAsync(
                        request(path),
                        HttpResponse.BodyHandlers.ofInputStream()
                )
                .get(10, TimeUnit.SECONDS);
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
