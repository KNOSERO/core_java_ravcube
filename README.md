# JCube

JCube to biblioteki dla aplikacji Spring Boot. Ułatwiają pracę z danymi, cache, zdarzeniami, wyszukiwaniem i strumieniami SSE. Udostępniają też moduły testowe oparte na Testcontainers.

## Pierwsze kroki

1. Otwórz [instalację](docs/getting-started/index.md) i dodaj repozytorium Maven oraz BOM JCube.
2. Wybierz [bibliotekę](docs/getting-started/project-map.md) i skopiuj jej konfigurację Spring.
3. Jeżeli potrzebujesz usług zewnętrznych w testach, dodaj [moduły testowe](docs/test-modules/index.md).

Przykład zależności Gradle po skonfigurowaniu GitHub Packages

~~~kotlin
dependencies {
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    implementation("com.ravcube.jcube.lib.cache:api")
}
~~~

Zaimportuj konfigurację w aplikacji Spring.

~~~java
@Configuration
@Import(CacheApiConfiguration.class)
class JcubeConfiguration {}
~~~

Pełne importy, przykład serwisu i konfigurację Redis znajdziesz w [Cache](docs/libraries/cache.md).

## Katalog

- [Data](docs/libraries/data.md) · [zapytania](docs/libraries/data/queries.md) · [widoki](docs/libraries/data/views.md)
- [Cache](docs/libraries/cache.md) · [Redis](docs/libraries/cache/redis.md)
- [Event](docs/libraries/event.md) · [transakcje](docs/libraries/event/transactions.md) · [Outbox](docs/libraries/outbox.md)
- [Search](docs/libraries/search.md) · [Stream](docs/libraries/stream.md) · [Pub/Sub dla Stream](docs/libraries/pubsub.md)
- [Logger](docs/libraries/logger.md) · [Idempotency](docs/libraries/idempotency.md)
- [Security](docs/libraries/security.md) · [Eureka](docs/libraries/eureka.md) · [Odporność](docs/libraries/fault-tolerance.md)
- [Moduły testowe](docs/test-modules/index.md) · [profile Spring](docs/getting-started/versions.md)

Pełna dokumentacja z przykładami i drzewem tematów jest dostępna na [GitHub Pages](https://knosero.github.io/jcube/).

## Praca z repozytorium

Wymagany jest JDK 21. Testy integracyjne korzystają z Dockera lub zgodnego środowiska kontenerowego.

~~~powershell
.\gradlew.bat check
.\gradlew.bat doc-dev
~~~

Na Linux i macOS użyj odpowiednio `./gradlew check` i `./gradlew doc-dev`. Dokumentacja lokalna jest dostępna pod adresem `http://127.0.0.1:3000`.

Wersje Spring i sposób ich sprawdzania opisuje [zgodność ze Springiem](knowledge/wiki/concepts/spring-compatibility.md).
