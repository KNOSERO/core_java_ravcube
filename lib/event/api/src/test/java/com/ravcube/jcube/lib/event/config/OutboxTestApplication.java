package com.ravcube.jcube.lib.event.config;

import com.ravcube.jcube.lib.event.publisher.ConfigRoutingEventPublisher;
import com.ravcube.jcube.lib.event.publisher.KafkaOutboxCommitPublisher;
import com.ravcube.jcube.lib.event.publisher.KafkaOutboxRollbackPublisher;
import com.ravcube.jcube.lib.event.outbox.EventOutboxConfiguration;
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import com.ravcube.jcube.test.common.container.TestContainerNetwork;
import java.util.Map;
import java.util.UUID;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.core.env.MapPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

@SpringBootConfiguration
@EnableAutoConfiguration
@Import({
        EventOutboxConfiguration.class,
        ConfigRoutingEventPublisher.class,
        LoggerConfiguration.class,
        KafkaOutboxCommitPublisher.class,
        KafkaOutboxRollbackPublisher.class
})
public class OutboxTestApplication implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        var connect = new GenericContainer<>(DockerImageName.parse("debezium/connect:3.0.0.Final"))
                .withNetwork(TestContainerNetwork.get())
                .withExposedPorts(8083)
                .withEnv("BOOTSTRAP_SERVERS", "kafka:19092")
                .withEnv("GROUP_ID", "outbox-" + id)
                .withEnv("CONFIG_STORAGE_TOPIC", "connect-configs-" + id)
                .withEnv("OFFSET_STORAGE_TOPIC", "connect-offsets-" + id)
                .withEnv("STATUS_STORAGE_TOPIC", "connect-status-" + id)
                .withEnv("CONFIG_STORAGE_REPLICATION_FACTOR", "1")
                .withEnv("OFFSET_STORAGE_REPLICATION_FACTOR", "1")
                .withEnv("STATUS_STORAGE_REPLICATION_FACTOR", "1")
                .waitingFor(Wait.forHttp("/connectors").forStatusCode(200));
        connect.start();
        var environment = context.getEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("outboxTestConnect", Map.of(
                "ravcube.event.outbox.connect.url", "http://" + connect.getHost() + ":" + connect.getMappedPort(8083),
                "ravcube.event.outbox.connect.name", "ravcube-outbox-" + id,
                "ravcube.event.outbox.connect.database-host", environment.getRequiredProperty("ravcube.testcontainers.postgres.network-host"),
                "ravcube.event.outbox.connect.database-name", environment.getRequiredProperty("ravcube.testcontainers.postgres.database"),
                "ravcube.event.outbox.connect.database-user", environment.getRequiredProperty("spring.datasource.username"),
                "ravcube.event.outbox.connect.database-password", environment.getRequiredProperty("spring.datasource.password"))));
        context.addApplicationListener(event -> {
            if (event instanceof ContextClosedEvent closed && closed.getApplicationContext() == context) {
                connect.stop();
            }
        });
    }
}
