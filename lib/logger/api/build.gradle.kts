plugins {
    `java-library`
}

dependencies {
    api(project(":lib:logger:common"))
    implementation(project(":lib:logger:core"))
}


dependencies {
    api(libs.spring.context)
}
