plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:cache:common"))
    implementation(libs.spring.data.redis)

    testImplementation(project(":test:awaitility"))
    testImplementation(project(":test:redis"))
    testImplementation(project(":lib:cache:api"))
}
