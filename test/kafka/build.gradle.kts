plugins {
    `java-library`
}

dependencies {
    api(project(":test:common"))
    api(libs.spring.kafka)
    api(libs.testcontainers.kafka)
    implementation(project(":test:awaitility"))
    if (providers.gradleProperty("springBootVersion").orNull?.startsWith("4.") == true) {
        runtimeOnly("org.springframework.boot:spring-boot-kafka")
    }
}
