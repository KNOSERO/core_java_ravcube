plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:outbox:common"))
    implementation(project(":lib:data:api"))
    implementation(project(":lib:logger:api"))
    implementation(libs.jackson.databind)
    implementation(libs.spring.context)
    implementation(libs.spring.boot.autoconfigure)
    implementation(libs.spring.tx)

    annotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
    annotationProcessor(libs.jakarta.persistence.api)
}
