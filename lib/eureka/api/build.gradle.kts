plugins {
    `java-library`
}

dependencies {
    api(libs.spring.cloud.starter.openfeign)
    implementation(project(":lib:eureka:core"))
}
