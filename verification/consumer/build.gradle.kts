plugins {
    java
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

val boot = providers.gradleProperty("springBootVersion").get()
val cloud = providers.gradleProperty("springCloudVersion").get()
val repository = providers.gradleProperty("jcubeRepository").get()

repositories {
    maven {
        url = uri(repository)
        content {
            includeGroupByRegex("""com\.ravcube\.jcube(\..*)?""")
        }
        if (providers.gradleProperty("useMavenPom").isPresent) {
            metadataSources {
                mavenPom()
                artifact()
                ignoreGradleMetadataRedirection()
            }
        }
    }
    if (providers.environmentVariable("GITHUB_ACTIONS").orNull == "true") {
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
    }
    mavenCentral()
}

val expectedSpring by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
}

dependencies {
    implementation(enforcedPlatform("org.springframework.boot:spring-boot-dependencies:$boot"))
    implementation(enforcedPlatform("org.springframework.cloud:spring-cloud-dependencies:$cloud"))
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    implementation("com.ravcube.jcube.lib.cache:api")
    implementation("com.ravcube.jcube.lib.data:api")
    implementation("com.ravcube.jcube.lib.event:api")
    implementation("com.ravcube.jcube.lib.eureka:api")
    implementation("com.ravcube.jcube.lib.search:api")
    implementation("com.ravcube.jcube.lib.security:api")
    testImplementation("com.ravcube.jcube.test:redis")
    testImplementation("com.ravcube.jcube.test:postgresql")
    add(expectedSpring.name, platform("org.springframework.boot:spring-boot-dependencies:$boot"))
    add(expectedSpring.name, "org.springframework:spring-context")
}

tasks.register("verifySpringSelection") {
    dependsOn(tasks.compileJava, tasks.compileTestJava)
    doLast {
        fun springVersion(configuration: Configuration) = configuration.incoming.resolutionResult
            .allComponents.mapNotNull { it.moduleVersion }
            .single { it.group == "org.springframework" && it.name == "spring-context" }.version
        val expected = springVersion(expectedSpring)
        val actual = springVersion(configurations.runtimeClasspath.get())
        check(actual == expected) { "Expected spring-context $expected, got $actual" }
        println("JCube consumer resolved spring-context $actual for Boot $boot")
    }
}
