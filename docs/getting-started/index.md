# Instalacja i pierwsze użycie

## 1. Dodaj repozytorium

Pakiety JCube są publikowane w GitHub Packages. Do pobierania potrzebujesz tokenu GitHub z dostępem do pakietów repozytorium.

Gradle, w `settings.gradle.kts`

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://maven.pkg.github.com/knosero/jcube") {
            credentials {
                username = providers.environmentVariable("GITHUB_ACTOR").orNull
                password = providers.environmentVariable("GITHUB_TOKEN").orNull
            }
        }
    }
}
```

Ustaw `GITHUB_ACTOR` na nazwę użytkownika GitHub, a `GITHUB_TOKEN` na token z uprawnieniem odczytu pakietów. Nie zapisuj tokenu w repozytorium.

Maven, w `pom.xml`

```xml
<repositories>
  <repository>
    <id>ravcube</id>
    <url>https://maven.pkg.github.com/knosero/jcube</url>
  </repository>
</repositories>
```

W `~/.m2/settings.xml` dodaj serwer o tym samym identyfikatorze.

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

## 2. Dodaj BOM i bibliotekę

BOM JCube ustala wersje wszystkich bibliotek JCube. Wpisz wersję wydania raz.
Wersję Spring Boot wybiera Twoja aplikacja. Spring Cloud dobierz do Boot, jeśli
korzystasz z integracji Cloud.

```kotlin
dependencies {
    implementation(enforcedPlatform("org.springframework.boot:spring-boot-dependencies:3.5.6"))
    implementation(platform("org.springframework.cloud:spring-cloud-dependencies:2025.0.1"))
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    implementation("com.ravcube.jcube.lib.cache:api")
}
```

Wersje przykładowe zastąp wersjami swojej aplikacji i wydania.
`enforcedPlatform` wymusza wersje z BOM Spring Boot. Zwykły `platform`
pozwala Gradle rozstrzygać konflikty wersji.

W Mavenie zaimportuj BOM w `dependencyManagement`. Jeśli aplikacja dziedziczy
po `spring-boot-starter-parent`, import Boot jest już skonfigurowany.

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-dependencies</artifactId>
      <version>3.5.6</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.cloud</groupId>
      <artifactId>spring-cloud-dependencies</artifactId>
      <version>2025.0.1</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
    <dependency>
      <groupId>com.ravcube.jcube</groupId>
      <artifactId>bom</artifactId>
      <version>1.2.3</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

Następnie dodaj bibliotekę bez wersji.

```xml
<dependency>
  <groupId>com.ravcube.jcube.lib.cache</groupId>
  <artifactId>api</artifactId>
</dependency>
```

## 3. Włącz konfigurację Spring

Dodaj konfigurację do aplikacji, aby Spring wykrył implementację cache.

```java
import com.ravcube.jcube.lib.cache.CacheStore;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = CacheStore.class)
class CacheConfiguration {}
```

Wstrzyknij `CacheStore` do serwisu Spring.

```java
import com.ravcube.jcube.lib.cache.CacheStore;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
class SessionCache {
    private final CacheStore cache;

    SessionCache(CacheStore cache) {
        this.cache = cache;
    }

    void save(String id, String value) {
        cache.put("session:" + id, value, Duration.ofMinutes(15));
    }
}
```

Domyślnie cache działa w pamięci. Aby użyć Redis, włącz profil `redis` i skonfiguruj połączenie. [Więcej o cache](../libraries/cache.md).

## 4. Wybierz kolejne biblioteki

[Przejdź do zestawienia bibliotek](project-map.md).
