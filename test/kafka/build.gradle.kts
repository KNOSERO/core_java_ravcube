plugins {
    `java-library`
}

dependencies {
    api(project(":test:common"))
    api(libs.spring.kafka)
    api(libs.testcontainers.kafka)
    implementation(project(":test:awaitility"))
}
