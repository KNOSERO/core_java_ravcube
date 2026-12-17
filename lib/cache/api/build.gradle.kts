plugins {
    `java-library`
}

dependencies {
    api(project(":lib:cache:common"))
    implementation(project(":lib:cache:core"))
    implementation(libs.spring.context)
}
