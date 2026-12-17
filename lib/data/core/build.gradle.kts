plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:data:common"))
    implementation(libs.spring.data.jpa)
    implementation(libs.querydsl.core)
    implementation(variantOf(libs.querydsl.jpa) { classifier("jakarta") })
    implementation(libs.blaze.api)
    implementation(libs.blaze.querydsl)
    runtimeOnly(libs.blaze.impl)
    if (providers.gradleProperty("springBootVersion").orNull?.startsWith("4.") == true) {
        runtimeOnly(libs.blaze.hibernate.modern)
    } else {
        runtimeOnly(libs.blaze.hibernate)
    }
}
