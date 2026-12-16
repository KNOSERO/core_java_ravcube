import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency

import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.tasks.GenerateModuleMetadata

plugins {
    `java-library`
}

val isCiBuild = providers.environmentVariable("CI")
    .map { it.equals("true", ignoreCase = true) }
    .orElse(false)

val verifyLibraryStructure by tasks.registering {
    group = "verification"
    description = "Verifies common, API facade, and core implementation dependency boundaries."
    notCompatibleWithConfigurationCache(
        "The task validates the complete configured project dependency graph."
    )

    doLast {
        val productionConfigurations = setOf(
            "api",
            "implementation",
            "compileOnlyApi",
            "compileOnly",
            "runtimeOnly"
        )
        val libraryProjects = subprojects.filter { it.path.startsWith(":lib:") }
        val libraryPaths = libraryProjects.mapTo(mutableSetOf()) { it.path }
        val dependenciesByProject = libraryProjects.associate { libraryProject ->
            libraryProject.path to productionConfigurations
                .flatMap { configurationName ->
                    libraryProject.configurations
                        .findByName(configurationName)
                        ?.dependencies
                        ?.withType(ProjectDependency::class.java)
                        ?.map(ProjectDependency::getPath)
                        .orEmpty()
                }
                .toSet()
        }
        val violations = mutableListOf<String>()

        val structuredFamilies = libraryPaths
            .mapNotNull { path ->
                val layer = path.substringAfterLast(":")
                path.substringBeforeLast(":").takeIf {
                    layer in setOf("api", "common", "core")
                }
            }
            .toSet()
            .filter { family ->
                setOf("api", "common", "core").all { layer ->
                    "$family:$layer" in libraryPaths
                }
            }

        structuredFamilies.forEach { family ->
            val api = "$family:api"
            val common = "$family:common"
            val core = "$family:core"

            if (common !in dependenciesByProject.getValue(api)) {
                violations += "$api must depend on $common"
            }
            if (api in dependenciesByProject.getValue(core)) {
                violations += "$core must not depend on its api facade $api"
            }
            if (common !in dependenciesByProject.getValue(core)) {
                violations += "$core must depend on $common"
            }
            if (core !in dependenciesByProject.getValue(api)) {
                violations += "$api must depend on its implementation module $core"
            }
            val apiImplementationDependencies = project(api)
                .configurations
                .findByName("implementation")
                ?.dependencies
                ?.withType(ProjectDependency::class.java)
                ?.map(ProjectDependency::getPath)
                .orEmpty()
            if (core !in apiImplementationDependencies) {
                violations += "$api must depend on $core through implementation"
            }
            if (api in dependenciesByProject.getValue(common)
                || core in dependenciesByProject.getValue(common)
            ) {
                violations += "$common must not depend on its api or core module"
            }
        }

        dependenciesByProject
            .filterKeys { it.endsWith(":common") }
            .forEach { (source, dependencies) ->
                dependencies
                    .filterNot { it == ":lib:common" || it.endsWith(":common") }
                    .forEach { target ->
                        violations += "$source may depend only on common library modules, not $target"
                    }
            }
val forbiddenCommonDependencyGroups = setOf(
            "co.elastic",
            "io.micrometer",
            "jakarta.persistence",
            "jakarta.servlet",
            "org.apache.kafka",
            "org.elasticsearch",
            "org.hibernate",
            "org.springframework",
            "org.testcontainers"
        )

        libraryProjects
            .filter { it.path.endsWith(":common") }
            .forEach { commonProject ->
                productionConfigurations
                    .mapNotNull(commonProject.configurations::findByName)
                    .flatMap { it.dependencies }
                    .filterNot { it is ProjectDependency }
                    .filter { dependency ->
                        forbiddenCommonDependencyGroups.any { forbiddenGroup ->
                            dependency.group == forbiddenGroup
                                || dependency.group?.startsWith("$forbiddenGroup.") == true
                        }
                    }
                    .forEach { dependency ->
                        violations += "${commonProject.path} must not depend on " +
                            "technical library ${dependency.group}:${dependency.name}"
                    }
            }

        dependenciesByProject
            .filterKeys { it.endsWith(":core") }
            .forEach { (source, dependencies) ->
                val sourceFamily = source.substringBeforeLast(":")
                dependencies
                    .filter { it.endsWith(":core") }
                    .filterNot { it.substringBeforeLast(":") == sourceFamily }
                    .forEach { target ->
                        violations += "$source must not depend on implementation module $target"
                    }
            }

        val visiting = linkedSetOf<String>()
        val visited = mutableSetOf<String>()

        fun visit(path: String) {
            if (path in visiting) {
                val cycle = (visiting.dropWhile { it != path } + path).joinToString(" -> ")
                violations += "production library dependency cycle: $cycle"
                return
            }
            if (!visited.add(path)) {
                return
            }

            visiting += path
            dependenciesByProject.getValue(path)
                .filter { it in libraryPaths }
                .forEach(::visit)
            visiting -= path
        }

        libraryPaths.forEach(::visit)

        if (violations.isNotEmpty()) {
            throw GradleException(
                violations.distinct().sorted().joinToString(
                    separator = "\n - ",
                    prefix = "Invalid library module structure:\n - "
                )
            )
        }

        logger.lifecycle(
            "Verified ${libraryProjects.size} library modules and " +
                "${structuredFamilies.size} api/common/core families."
        )
    }
}

subprojects {
    val modulePath = path.removePrefix(":lib:").split(':')
    group = (listOf("com.ravcube.jcube.lib") + modulePath.dropLast(1)).joinToString(".")
    version = providers.gradleProperty("releaseVersion").orElse("1.0.0-SNAPSHOT").get()

    val library = this
    val moduleArtifactId = modulePath.last()
    val githubRepository = providers.environmentVariable("GITHUB_REPOSITORY").orElse("KNOSERO/jcube").get()
    pluginManager.withPlugin("java-library") {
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
    }

    tasks.withType<Test>().configureEach {
        outputs.upToDateWhen { false }
        testLogging {
            events("failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            showCauses = true
            showStackTraces = true
            showStandardStreams = isCiBuild.get()
        }
    }

    pluginManager.withPlugin("java-library") {
        tasks.named("check") {
            dependsOn(project(":lib").tasks.named("verifyLibraryStructure"))
        }
    }
}

tasks.named("check") {
    dependsOn(verifyLibraryStructure)
}
