package com.ravcube.jcube.lib.pubsub.core;

import com.ravcube.jcube.lib.pubsub.PubSubMessageHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration(proxyBeanMethods = false)
@Profile("redis")
@Import(RedisPubSubPublisher.class)
public class RedisPubSubConfiguration {

    @Bean
    RedisMessageListenerContainer redisPubSubMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            List<PubSubMessageHandler> handlers
    ) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        for (PubSubMessageHandler handler : handlers) {
            String channel = handler.channel();
            if (channel == null || channel.isBlank()) {
                throw new IllegalArgumentException("Pub/Sub handler channel must not be blank");
            }
            container.addMessageListener(
                    (message, pattern) -> handler.onMessage(
                            new String(message.getBody(), StandardCharsets.UTF_8)
                    ),
                    new ChannelTopic(channel)
            );
        }
        return container;
    }
}
