plugins {
    `java-library`
}

dependencies {
    api(project(":lib:logger:common"))
    implementation(project(":lib:logger:core"))
}

dependencies {
    testImplementation(libs.junit.jupiter)
    runtimeOnly(libs.junit.launcher)
}


dependencies {
    api(libs.spring.context)
}
