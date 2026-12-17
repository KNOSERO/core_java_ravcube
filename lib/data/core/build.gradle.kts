plugins {
    `java-library`
}

val springBootVersion = providers.gradleProperty("springBootVersion").orElse(libs.versions.spring.boot)

dependencies {
    implementation(project(":lib:data:common"))
    implementation(libs.spring.data.jpa)
    implementation(libs.querydsl.core)
    implementation(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    implementation(libs.blaze.api)
    implementation(libs.blaze.querydsl)
    runtimeOnly(libs.blaze.impl)
    if (springBootVersion.get().startsWith("4.")) {
        runtimeOnly(libs.blaze.hibernate.modern)
    } else {
        runtimeOnly(libs.blaze.hibernate)
    }
}
