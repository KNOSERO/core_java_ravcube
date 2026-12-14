plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:search:common"))
    implementation(libs.spring.data.elasticsearch)

    testImplementation(project(":lib:search:api"))
    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:elasticsearch"))
}
