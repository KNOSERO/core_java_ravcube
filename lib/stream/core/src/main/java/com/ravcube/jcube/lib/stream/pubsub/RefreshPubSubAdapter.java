package com.ravcube.jcube.lib.stream.pubsub;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.lib.logger.Logger;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import com.ravcube.jcube.lib.pubsub.PubSubMessageHandler;
import com.ravcube.jcube.lib.pubsub.PubSubPublisher;
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshMessage;
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshNotifier;
import com.ravcube.jcube.lib.stream.domain.Refresh;
import com.ravcube.jcube.lib.stream.sse.StreamRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.util.Objects;

@Component
final class RefreshPubSubAdapter implements RefreshNotifier, PubSubMessageHandler {

    private static final String CHANNEL_PREFIX = "ravcube:stream:refresh:";

    private final String channel;
    private final PubSubPublisher publisher;
    private final ObjectMapper objectMapper;
    private final StreamRegistry registry;
    private final Logger logger;

    RefreshPubSubAdapter(
            @Value("${ravcube.stream.pubsub.service-name:${spring.application.name:application}}") String serviceName,
            PubSubPublisher publisher,
            ObjectProvider<ObjectMapper> objectMapper,
            StreamRegistry registry,
            LoggerFactory loggerFactory
    ) {
        if (serviceName == null || serviceName.isBlank()) {
            throw new IllegalArgumentException("service-name must not be blank");
        }
        this.channel = CHANNEL_PREFIX + serviceName;
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
        this.objectMapper = objectMapper.getIfAvailable(ObjectMapper::new);
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
        this.logger = Objects.requireNonNull(loggerFactory, "loggerFactory must not be null")
                .getLogger(getClass());
    }

    @Override
    public void publish(RefreshMessage message) {
        Objects.requireNonNull(message, "message must not be null");
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("Refresh message must be published inside an active transaction");
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publishToRedis(message);
            }
        });
    }

    @Override
    public String channel() {
        return channel;
    }

    @Override
    public void onMessage(String payload) {
        try {
            RefreshMessage message = objectMapper.readValue(payload, RefreshMessage.class);
            registry.publish(new Refresh(
                    message.resourceName(),
                    message.resourceId(),
                    message.version()
            ));
        } catch (IOException | RuntimeException exception) {
            logger.error("Failed to process Stream refresh message", exception);
        }
    }

    private void publishToRedis(RefreshMessage message) {
        try {
            publisher.publish(channel, objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException | RuntimeException exception) {
            logger.error("Pub/Sub publish failed for Stream channel {}", exception, channel);
        }
    }
}
