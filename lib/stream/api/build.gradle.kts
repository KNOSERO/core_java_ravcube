plugins {
    `java-library`
}

dependencies {
    api(project(":lib:stream:common"))
    implementation(project(":lib:stream:core"))
    implementation(project(":lib:logger:api"))
    implementation(project(":lib:pubsub:api"))
    testImplementation(project(":lib:stream:core"))
    testImplementation(project(":lib:pubsub:common"))
    testImplementation(project(":lib:logger:core"))

    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
    testImplementation(libs.jackson.databind)
    testImplementation(libs.spring.tx)
    testImplementation(libs.spring.web)
    testImplementation(libs.spring.test)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.rest.assured)
    testRuntimeOnly(libs.junit.launcher)
}
