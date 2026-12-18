plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    id("com.vanniktech.maven.publish.base") version "0.37.0" apply false
}

val releaseVersion = providers.gradleProperty("releaseVersion").orElse("1.0.0-SNAPSHOT")
val springBootVersion = providers.gradleProperty("springBootVersion")
    .orElse(libs.versions.spring.boot)
val springCloudVersion = providers.gradleProperty("springCloudVersion")
    .orElse(libs.versions.spring.cloud)
val isGitHubActions = providers.environmentVariable("GITHUB_ACTIONS").orNull == "true"

allprojects {
    version = releaseVersion.get()
    repositories {
        if (isGitHubActions) {
            maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        }
        mavenCentral()
    }
    apply(from = rootProject.file("gradle/podman-testcontainers.gradle"))

    pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
        extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension> {
            compilerOptions {
                languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_1)
                apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_1)
            }
        }
    }

    pluginManager.withPlugin("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(21))
        }

        // Build and test against the selected Spring versions without exporting them.
        val dependencyBaseline = configurations.create("dependencyBaseline") {
            isCanBeConsumed = false
            isCanBeResolved = false
        }
        dependencies {
            add(dependencyBaseline.name, enforcedPlatform("org.springframework.boot:spring-boot-dependencies:${springBootVersion.get()}"))
            add(dependencyBaseline.name, platform("org.springframework.cloud:spring-cloud-dependencies:${springCloudVersion.get()}"))
            add(dependencyBaseline.name, enforcedPlatform("org.testcontainers:testcontainers-bom:${libs.versions.testcontainers.get()}"))
            add("testImplementation", libs.junit.jupiter)
            add("testRuntimeOnly", libs.junit.launcher)
        }
        configurations.matching { configuration ->
            configuration.name in setOf(
                "compileClasspath", "runtimeClasspath", "annotationProcessor",
                "testCompileClasspath", "testRuntimeClasspath", "testAnnotationProcessor"
            )
        }.configureEach {
            extendsFrom(dependencyBaseline)
        }
        tasks.withType<Test>().configureEach {
            useJUnitPlatform()
            systemProperty("junit.jupiter.execution.parallel.enabled", "true")
            systemProperty("junit.jupiter.execution.parallel.mode.classes.default", "concurrent")
            systemProperty("junit.jupiter.execution.parallel.mode.default", "same_thread")
            systemProperty("junit.jupiter.execution.parallel.config.strategy", "fixed")
            systemProperty("junit.jupiter.execution.parallel.config.fixed.parallelism", "2")
            systemProperty("junit.jupiter.execution.parallel.config.fixed.max-pool-size", "2")
        }
    }
}

val docsPort = providers.gradleProperty("docsPort").orElse("3000")
val docsContainerCommand = providers.gradleProperty("containerCommand").orElse("")
val docsPowerShellScript = layout.projectDirectory.file("scripts/docs.ps1")
val docsShellScript = layout.projectDirectory.file("scripts/docs.sh")
val isWindows = System.getProperty("os.name").lowercase().contains("windows")

fun docsCommand(mode: String): List<String> =
    if (isWindows) {
        listOf(
            "powershell",
            "-NoProfile",
            "-ExecutionPolicy",
            "Bypass",
            "-File",
            docsPowerShellScript.asFile.absolutePath,
            mode,
            "-Port",
            docsPort.get(),
            "-ContainerCommand",
            docsContainerCommand.get()
        )
    } else {
        listOf(
            "bash",
            docsShellScript.asFile.absolutePath,
            mode,
            "--port",
            docsPort.get(),
            "--container-command",
            docsContainerCommand.get()
        )
    }

tasks.register<Exec>("doc-build") {
    group = "documentation"
    description = "Builds the complete static Markdown documentation site through Docker or Podman."

    inputs.dir("docs")
    inputs.file("docs-site/Dockerfile")
    inputs.file("docs-site/package.json")
    inputs.file("docs-site/docusaurus.config.js")
    inputs.file("docs-site/sidebars.js")
    inputs.file(if (isWindows) docsPowerShellScript else docsShellScript)
    outputs.dir("docs-site/build")

    commandLine(docsCommand("build"))
}

tasks.register<Exec>("doc-dev") {
    group = "documentation"
    description = "Serves the Markdown documentation site in development mode with live rebuilds."

    inputs.dir("docs")
    inputs.file("docs-site/Dockerfile")
    inputs.file("docs-site/package.json")
    inputs.file("docs-site/docusaurus.config.js")
    inputs.file("docs-site/sidebars.js")
    inputs.file(if (isWindows) docsPowerShellScript else docsShellScript)

    commandLine(docsCommand("dev"))
}
