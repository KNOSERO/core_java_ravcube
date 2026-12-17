plugins {
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    api(project(":lib:event:common"))
    implementation(project(":lib:event:core"))
    compileOnlyApi(project(":lib:event:core"))
    implementation(project(":lib:outbox:common"))
    implementation(project(":lib:logger:api"))
    api(libs.spring.context)
    testImplementation(project(":lib:event:core"))
    testImplementation(project(":lib:outbox:api"))
    testImplementation(project(":lib:outbox:core"))
    testImplementation(project(":lib:data:api"))
    testImplementation(project(":lib:logger:core"))
    testImplementation(project(":test:kafka"))
    testImplementation(project(":test:postgresql"))
    testImplementation(project(":test:awaitility"))
    testImplementation(libs.spring.jdbc)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.tx)
    if (springBootVersion.get().startsWith("4.")) {
        testRuntimeOnly("org.springframework.boot:spring-boot-kafka")
    }
}
