package com.ravcube.lib.stream.config;

import com.ravcube.lib.pubsub.PubSubApiConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(PubSubApiConfiguration.class)
@ComponentScan(basePackages = "com.ravcube.lib.stream")
public class StreamApiConfiguration {
}
