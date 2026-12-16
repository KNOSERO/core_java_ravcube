plugins {
    `java-library`
}

dependencies {
    api(libs.idempotency.spring.boot.starter)
    implementation(project(":lib:cache:api"))
    implementation(libs.idempotency.inmemory)
    implementation(libs.spring.web)

    testImplementation(project(":lib:cache:core"))
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:common"))
    testImplementation(project(":test:redis"))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.rest.assured)
    testImplementation(libs.spring.test)
    testRuntimeOnly(libs.junit.launcher)
}
