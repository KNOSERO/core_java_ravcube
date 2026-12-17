plugins {
    `java-library`
}

dependencies {
    api(project(":test:common"))
    api(libs.spring.boot.autoconfigure)
    api(libs.spring.cloud.starter.loadbalancer)
}
