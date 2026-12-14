plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:pubsub:common"))
    implementation(libs.spring.data.redis)
    implementation(libs.spring.context)
}
