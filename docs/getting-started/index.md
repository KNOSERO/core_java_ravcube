# Getting Started

This project is a Gradle multi-module repository. Production code lives under
`lib:*`. Reusable test infrastructure lives under `test:*`.

## Basic workflow

1. Choose the module that already owns the technical capability.
2. Add a Gradle dependency on that module.
3. Enable the required Spring profile, if the module is profile-based.
4. Use the public API shown in the documentation.
5. Use matching `test:*` modules for container-based integration tests.

## Example

To use Redis-backed cache in an application module:

```kotlin
dependencies {
    implementation(project(":lib:cache:core"))

    testImplementation(project(":test:redis"))
}
```

Then enable profiles in tests:

```java
import static com.ravcube.jcube.test.redis.RedisTestProfiles.TEST_REDIS_PROFILE;

@ActiveProfiles({"redis", TEST_REDIS_PROFILE})
@SpringBootTest
class RedisCacheIntegrationTest {
}
```

## Use a published Maven package

Each version tag publishes the library modules to
[GitHub Packages](https://github.com/KNOSERO/core_java_ravcube/packages).
For example, to use the cache API at tag `v1.2.3`, add this repository and
dependency to your Maven `pom.xml`.

```xml
<repositories>
  <repository>
    <id>ravcube</id>
    <url>https://maven.pkg.github.com/knosero/core_java_ravcube</url>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>com.ravcube.jcube.lib.cache</groupId>
    <artifactId>api</artifactId>
    <version>1.2.3</version>
  </dependency>
</dependencies>
```

GitHub Packages requires authentication for Maven downloads. Add a matching
server to `~/.m2/settings.xml` and set the environment variables to your GitHub
username and a token with package read access.

```xml
<settings>
  <servers>
    <server>
      <id>ravcube</id>
      <username>${env.GITHUB_ACTOR}</username>
      <password>${env.GITHUB_TOKEN}</password>
    </server>
  </servers>
</settings>
```

For other modules, use `com.ravcube.jcube.lib.<family>` as the group and the module
name as the artifact, for example `com.ravcube.jcube.lib.event:api`. Modules directly
under `lib` use the group `com.ravcube.jcube.lib`.

## What not to do

Do not copy container setup, Redis host properties, Kafka broker URLs, or
Elasticsearch URLs into every test. The `test:*` modules exist to centralize
that work.
