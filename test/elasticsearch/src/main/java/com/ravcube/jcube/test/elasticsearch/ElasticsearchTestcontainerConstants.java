package com.ravcube.jcube.test.elasticsearch;

interface ElasticsearchTestcontainerConstants {

    String PROPERTY_SOURCE_NAME = "ravcubeTestElasticsearchContainer";
    String ELASTICSEARCH_PROFILE = "test-elasticsearch";
    String ELASTICSEARCH_ENABLED_PROPERTY = "ravcube.testcontainers.elasticsearch.enabled";
    String ELASTICSEARCH_IMAGE_PROPERTY = "ravcube.testcontainers.elasticsearch.image";
    String ELASTICSEARCH_URIS_PROPERTY = "ravcube.search.uris";
    String DEFAULT_ELASTICSEARCH_IMAGE = "docker.elastic.co/elasticsearch/elasticsearch:8.14.3";
    String ELASTICSEARCH_9_IMAGE = "docker.elastic.co/elasticsearch/elasticsearch:9.5.6";
    String ELASTICSEARCH_SHUTDOWN_HOOK_NAME = "ravcube-test-elasticsearch-stop";
}
