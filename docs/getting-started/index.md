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

## 2. Dodaj bibliotekę

Przykład dla pamięci podręcznej. Zastąp `1.2.3` wersją wydania, którego używasz.

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.cache:api:1.2.3")
}
```

Odpowiednik w Mavenie

```xml
<dependency>
  <groupId>com.ravcube.jcube.lib.cache</groupId>
  <artifactId>api</artifactId>
  <version>1.2.3</version>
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
