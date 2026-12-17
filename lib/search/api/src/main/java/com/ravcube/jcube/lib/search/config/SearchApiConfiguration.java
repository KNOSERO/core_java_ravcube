package com.ravcube.jcube.lib.search.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(ElasticsearchRepositoryConfig.class)
public class SearchApiConfiguration {
}
