plugins {
    `java-library`
}

dependencies {
    implementation(platform(libs.spring.cloud.dependencies))
    implementation(libs.spring.cloud.starter.eureka.client)
    implementation(libs.jackson.databind)

    testImplementation(libs.spring.cloud.starter.openfeign)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.web)
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:eureka"))
    testRuntimeOnly(libs.junit.launcher)
}
