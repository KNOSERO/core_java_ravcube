package com.ravcube.jcube.lib.event.outbox;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.lib.logger.Logger;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.ApplicationListener;

final class OutboxConnectorRegistrar implements ApplicationListener<ApplicationReadyEvent>, DisposableBean {

    private final OutboxConnectProperties properties;
    private final ObjectMapper json;
    private final Map<String, String> config;
    private final URI endpoint;
    private final Logger logger;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ScheduledExecutorService registration = Executors.newSingleThreadScheduledExecutor(
            Thread.ofPlatform().daemon().name("outbox-connector-registration").factory());
    private final AtomicBoolean started = new AtomicBoolean();

    OutboxConnectorRegistrar(OutboxConnectProperties properties, ObjectMapper json, Logger logger, String schema, String table) {
        this.properties = properties;
        this.json = json;
        this.logger = logger;
        validate(properties);
        String name = properties.name();
        String replicationName = name.replace('-', '_');
        endpoint = URI.create(properties.url().toString().replaceAll("/+$", "") + "/connectors/" + name + "/config");
        config = Map.ofEntries(
                Map.entry("name", name),
                Map.entry("connector.class", "io.debezium.connector.postgresql.PostgresConnector"),
                Map.entry("database.hostname", properties.databaseHost()),
                Map.entry("database.port", Integer.toString(properties.databasePort())),
                Map.entry("database.user", properties.databaseUser()),
                Map.entry("database.password", properties.databasePassword()),
                Map.entry("database.dbname", properties.databaseName()),
                Map.entry("topic.prefix", name),
                Map.entry("plugin.name", "pgoutput"),
                Map.entry("slot.name", replicationName),
                Map.entry("publication.name", replicationName),
                Map.entry("publication.autocreate.mode", "filtered"),
                Map.entry("snapshot.mode", "initial"),
                Map.entry("schema.include.list", schema),
                Map.entry("table.include.list", schema + "." + table),
                Map.entry("transforms", "outbox"),
                Map.entry("transforms.outbox.type", "io.debezium.transforms.outbox.EventRouter"),
                Map.entry("transforms.outbox.table.field.event.id", "id"),
                Map.entry("transforms.outbox.table.field.event.key", "aggregateid"),
                Map.entry("transforms.outbox.table.field.event.payload", "payload"),
                Map.entry("transforms.outbox.route.by.field", "aggregatetype"),
                Map.entry("transforms.outbox.route.topic.replacement", "${routedByValue}"),
                Map.entry("transforms.outbox.table.expand.json.payload", "true"),
                Map.entry("transforms.outbox.table.fields.additional.placement", "source:header:source,type:header:__TypeId__"),
                Map.entry("key.converter", "org.apache.kafka.connect.storage.StringConverter"),
                Map.entry("value.converter", "org.apache.kafka.connect.json.JsonConverter"),
                Map.entry("value.converter.schemas.enable", "false"));
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (!started.compareAndSet(false, true)) {
            return;
        }
        // JPA has initialized the tables by this point. Registration must not prevent
        // the application from writing durable outbox records while Connect is down.
        registration.scheduleWithFixedDelay(() -> {
            try {
                if (register()) {
                    registration.shutdown();
                }
            } catch (IOException exception) {
                logger.warn("Cannot reach Kafka Connect for outbox connector {}. Retrying.", properties.name());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException exception) {
                logger.error("Outbox connector {} registration failed with {}. Retrying.",
                        properties.name(), exception.getClass().getSimpleName());
            }
        }, 0, 30, TimeUnit.SECONDS);
    }

    private boolean register() throws IOException, InterruptedException {
        HttpResponse<String> current = send(request().GET().build());
        if (current.statusCode() == 200 && matches(json.readTree(current.body()))) {
            return true;
        }
        if (current.statusCode() != 200 && current.statusCode() != 404) {
            logger.warn("Cannot read outbox connector {} from Kafka Connect, HTTP {}. Retrying.",
                    properties.name(), current.statusCode());
            return false;
        }
        HttpResponse<String> updated = send(request().header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(config))).build());
        if (updated.statusCode() >= 200 && updated.statusCode() < 300) {
            return true;
        }
        logger.warn("Kafka Connect rejected outbox connector {} configuration, HTTP {}. Retrying.",
                properties.name(), updated.statusCode());
        return false;
    }

    @Override
    public void destroy() {
        registration.shutdownNow();
        http.close();
    }

    private boolean matches(JsonNode current) {
        return config.entrySet().stream().allMatch(entry -> entry.getValue().equals(current.path(entry.getKey()).asText()));
    }

    private HttpRequest.Builder request() {
        HttpRequest.Builder request = HttpRequest.newBuilder(endpoint).timeout(Duration.ofSeconds(10));
        if (present(properties.username())) {
            String credentials = properties.username() + ":" + properties.password();
            request.header("Authorization", "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8)));
        }
        return request;
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void validate(OutboxConnectProperties settings) {
        if (settings.url() == null || settings.url().getHost() == null || settings.url().getUserInfo() != null
                || !("http".equalsIgnoreCase(settings.url().getScheme()) || "https".equalsIgnoreCase(settings.url().getScheme()))
                || settings.url().getQuery() != null || settings.url().getFragment() != null) {
            throw new IllegalArgumentException("Configure a Kafka Connect HTTP URL in ravcube.event.outbox.connect.url");
        }
        if (settings.name() == null || !settings.name().matches("[a-z][a-z0-9-]{0,62}")) {
            throw new IllegalArgumentException("Configure a unique lowercase connector name in ravcube.event.outbox.connect.name");
        }
        if (!present(settings.databaseHost()) || !present(settings.databaseName()) || !present(settings.databaseUser())
                || !present(settings.databasePassword()) || settings.databasePort() < 1 || settings.databasePort() > 65535) {
            throw new IllegalArgumentException("Configure the PostgreSQL connection for Kafka Connect under ravcube.event.outbox.connect");
        }
        if (present(settings.username()) != present(settings.password())) {
            throw new IllegalArgumentException("Configure both Kafka Connect username and password, or neither");
        }
    }

    private boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
