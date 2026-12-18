package com.ravcube.jcube.lib.eureka.test;

import com.ravcube.jcube.lib.eureka.client.TestClient;
import com.ravcube.jcube.lib.eureka.config.EurekaCoreTestApplication;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static com.ravcube.jcube.test.awaitility.Eventually.untilSucceeds;
import static com.ravcube.jcube.test.eureka.EurekaTestProfiles.TEST_EUREKA_PROFILE;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ActiveProfiles({"eureka", TEST_EUREKA_PROFILE})
@SpringBootTest(
        classes = EurekaCoreTestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "ravcube.testcontainers.eureka.enabled=false",
                "eureka.client.enabled=false"
        }
)
class EurekaRegistrationContainerTest {

    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration RETRY_DELAY = Duration.ofMillis(250);

    @Autowired
    private TestClient testClient;

    @Test
    void shouldCallServiceThroughEurekaUsingTestClient() {
        String response = untilSucceeds(WAIT_TIMEOUT, RETRY_DELAY, testClient::ping);
        assertEquals("pong", response);
    }
}
