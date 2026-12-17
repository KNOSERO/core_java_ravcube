package com.ravcube.jcube.lib.stream.config;

import com.ravcube.jcube.lib.pubsub.PubSubApiConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(PubSubApiConfiguration.class)
@ComponentScan(basePackages = "com.ravcube.jcube.lib.stream")
public class StreamApiConfiguration {
}
