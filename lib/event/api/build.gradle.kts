plugins {
    `java-library`
}

dependencies {
    api(project(":lib:event:common"))
    implementation(project(":lib:event:core"))
    compileOnlyApi(project(":lib:event:core"))
    implementation(project(":lib:outbox:common"))
    implementation(project(":lib:logger:api"))
    api(libs.spring.context)

    testImplementation(libs.junit.jupiter)
    testImplementation(project(":lib:event:core"))
    testImplementation(project(":lib:outbox:api"))
    testImplementation(project(":lib:outbox:core"))
    testImplementation(project(":lib:data"))
    testImplementation(project(":lib:logger:core"))
    testImplementation(project(":test:kafka"))
    testImplementation(project(":test:postgresql"))
    testImplementation(project(":test:awaitility"))
    testImplementation(libs.spring.jdbc)
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.tx)
    testRuntimeOnly(libs.junit.launcher)
}
