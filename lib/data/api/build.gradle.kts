plugins {
    `java-library`
}

dependencies {
    api(project(":lib:data:common"))
    implementation(project(":lib:data:core"))
    compileOnlyApi(project(":lib:data:core"))

    api(libs.spring.data.jpa)
    api(libs.querydsl.core)
    api(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    api(libs.blaze.api)
    api(libs.blaze.spring)

    testImplementation(project(":test:postgresql"))
    testAnnotationProcessor(variantOf(libs.querydsl.apt) { classifier("jakarta") })
    testAnnotationProcessor(libs.jakarta.persistence.api)
    testAnnotationProcessor(libs.jakarta.annotation.api)
}
