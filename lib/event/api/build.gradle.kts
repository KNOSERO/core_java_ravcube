plugins {
    `java-library`
}

dependencies {
    api(project(":lib:event:common"))
    implementation(project(":lib:event:core"))
    implementation(project(":lib:logger:api"))
    api(libs.spring.context)

    testImplementation(libs.junit.jupiter)
    testImplementation(project(":lib:event:core"))
    testImplementation(project(":lib:logger:core"))
    testImplementation(project(":test:kafka"))
    testImplementation(libs.spring.test)
    testImplementation(libs.spring.tx)
    runtimeOnly(libs.junit.launcher)
}
