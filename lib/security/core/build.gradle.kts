plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:security:common"))
    implementation(platform(libs.spring.cloud.dependencies))
    implementation(libs.spring.cloud.starter.openfeign)
    implementation(libs.spring.boot.security)
    implementation(libs.spring.boot.oauth2.resource.server)
    implementation(libs.spring.web)
    compileOnly(libs.jakarta.servlet.api)

    testImplementation(libs.spring.test)
    testImplementation(libs.jakarta.servlet.api)
    testImplementation(project(":test:keycloak"))
    testImplementation(libs.rest.assured)
    testRuntimeOnly(libs.junit.launcher)
}
