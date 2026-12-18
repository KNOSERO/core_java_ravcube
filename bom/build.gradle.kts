import org.gradle.api.publish.maven.MavenPublication

plugins {
    `java-platform`
    `maven-publish`
}

group = "com.ravcube.jcube"

val libraryPaths = rootProject.project(":lib").subprojects
    .filter { it.buildFile.isFile }
    .map { it.path }
val testPaths = rootProject.project(":test").subprojects
    .filter { it.buildFile.isFile }
    .map { it.path }

dependencies {
    constraints {
        libraryPaths.forEach { api(project(it)) }
        testPaths.forEach { api(project(it)) }
    }
}

publishing {
    publications {
        create<MavenPublication>("bom") {
            from(components["javaPlatform"])
            artifactId = "bom"
            pom {
                name.set("JCube BOM")
                url.set("https://github.com/" + providers.environmentVariable("GITHUB_REPOSITORY").orElse("KNOSERO/jcube").get())
            }
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/" +
                providers.environmentVariable("GITHUB_REPOSITORY").orElse("KNOSERO/jcube").get().lowercase())
            credentials {
                username = providers.environmentVariable("GITHUB_ACTOR").orNull
                password = providers.environmentVariable("GITHUB_TOKEN").orNull
            }
        }
    }
}

if (providers.gradleProperty("centralRelease").orNull == "true" ||
    providers.gradleProperty("stageCentral").orNull == "true") {
    apply(from = rootProject.file("gradle/central-publishing.gradle"))
}
