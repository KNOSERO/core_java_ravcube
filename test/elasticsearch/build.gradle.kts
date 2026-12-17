plugins {
    `java-library`
}

dependencies {
    api(project(":test:common"))
    api(libs.testcontainers.elasticsearch)
}
