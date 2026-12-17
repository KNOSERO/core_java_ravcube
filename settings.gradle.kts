pluginManagement {
    repositories {
        if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
            maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "jcube"
include("bom")
include("lib")
include("lib:common")
include("lib:cache:common")
include("lib:cache:api")
include("lib:cache:core")
include("lib:pubsub:common")
include("lib:pubsub:api")
include("lib:pubsub:core")
include("lib:idempotency:core")
include("lib:search:api")
include("lib:search:common")
include("lib:search:core")
include("lib:security:api")
include("lib:security:common")
include("lib:security:core")
include("lib:logger:common")
include("lib:logger:api")
include("lib:logger:core")
include("lib:stream:common")
include("lib:stream:api")
include("lib:stream:core")
include("lib:eureka:api")
include("lib:eureka:core")
include("lib:fault-tolerance:core")
include("lib:data:common")
include("lib:data:core")
include("lib:data:api")
include("lib:event:common")
include("lib:event:api")
include("lib:event:core")
include("lib:outbox:common")
include("lib:outbox:api")
include("lib:outbox:core")
include("test:elasticsearch")
include("test:awaitility")
include("test:common")
include("test:eureka")
include("test:kafka")
include("test:keycloak")
include("test:postgresql")
include("test:redis")
