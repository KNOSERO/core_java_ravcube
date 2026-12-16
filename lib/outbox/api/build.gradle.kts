plugins {
    `java-library`
}

dependencies {
    api(project(":lib:outbox:common"))
    api(project(":lib:event:api"))
    implementation(project(":lib:outbox:core"))
    api(libs.spring.context)
}
