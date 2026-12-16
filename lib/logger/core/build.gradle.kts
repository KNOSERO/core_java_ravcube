plugins {
    `java-library`
}

dependencies {
    implementation(project(":lib:logger:common"))
    implementation(libs.spring.context)
    implementation(libs.spring.jcl)

    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.launcher)
}
