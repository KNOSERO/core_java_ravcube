plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":lib:stream:common"))
    implementation(project(":lib:logger:api"))
    implementation(project(":lib:pubsub:api"))
    implementation(libs.jackson.databind)
    implementation(libs.spring.context)
    implementation(libs.spring.tx)
    implementation(libs.spring.web)
    implementation(libs.spring.boot.autoconfigure)

    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}

kotlin {
    jvmToolchain(21)
}
