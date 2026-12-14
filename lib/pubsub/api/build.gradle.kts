plugins {
    `java-library`
}

dependencies {
    api(project(":lib:pubsub:common"))
    implementation(project(":lib:pubsub:core"))
    api(libs.spring.context)
}
