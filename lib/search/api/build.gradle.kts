plugins {
    `java-library`
}

dependencies {
    api(project(":lib:search:common"))
    implementation(project(":lib:search:core"))
    api(libs.spring.data.elasticsearch)
}
