plugins {
    `java-library`
}

dependencies {
    api(project(":test:common"))
    api(libs.testcontainers.postgresql)
    runtimeOnly(libs.postgresql)
}
