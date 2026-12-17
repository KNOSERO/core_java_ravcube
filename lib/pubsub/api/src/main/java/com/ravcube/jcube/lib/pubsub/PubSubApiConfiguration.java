package com.ravcube.jcube.lib.pubsub;

import com.ravcube.jcube.lib.pubsub.core.RedisPubSubConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** Enables the configured Pub/Sub transport. */
@Configuration(proxyBeanMethods = false)
@Import(RedisPubSubConfiguration.class)
public class PubSubApiConfiguration {
}
