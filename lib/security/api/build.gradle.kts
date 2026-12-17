plugins {
    `java-library`
}

dependencies {
    api(project(":lib:security:common"))
    implementation(project(":lib:security:core"))
    implementation(libs.spring.context)
}
