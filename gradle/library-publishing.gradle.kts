import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.tasks.GenerateModuleMetadata

val library = project
val moduleArtifactId = name
val githubRepository = providers.environmentVariable("GITHUB_REPOSITORY").orElse("KNOSERO/jcube").get()
apply(plugin = "maven-publish")
tasks.withType<GenerateModuleMetadata>().configureEach {
    // Spring versions are supplied by the consuming application's BOM.
    suppressedValidationErrors.add("dependencies-without-versions")
}
val classpaths = listOf("compileClasspath", "runtimeClasspath")
    .map { configurations.named(it) }
extensions.configure<PublishingExtension> {
    publications {
        create<MavenPublication>("library") {
            from(library.components["java"])
            artifactId = moduleArtifactId
            pom {
                name.set(moduleArtifactId)
                url.set("https://github.com/$githubRepository")
                // Maven requires versions in dependency declarations. Gradle
                // metadata stays versionless for Spring, allowing the app BOM
                // to select versions. Maven applications can override these
                // fallback versions through their dependencyManagement.
                withXml {
                    val root = asElement()
                    val versions by lazy {
                        classpaths.flatMap { classpath ->
                            classpath.get().incoming.resolutionResult.allComponents
                                .mapNotNull { it.moduleVersion }
                        }.associate { "${it.group}:${it.name}" to it.version }
                    }
                    val dependencies = root.getElementsByTagName("dependency")
                    for (index in 0 until dependencies.length) {
                        val dependency = dependencies.item(index) as org.w3c.dom.Element
                        if (dependency.getElementsByTagName("version").length != 0) continue
                        val group = dependency.getElementsByTagName("groupId").item(0).textContent
                        val name = dependency.getElementsByTagName("artifactId").item(0).textContent
                        val resolved = versions["$group:$name"]
                            ?: error("No Maven version resolved for $group:$name")
                        val version = root.ownerDocument.createElement("version")
                        version.textContent = resolved
                        val scope = dependency.getElementsByTagName("scope").item(0)
                        dependency.insertBefore(version, scope)
                    }
                }
            }
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/${githubRepository.lowercase()}")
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
