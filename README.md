<div align="center">

# JCube

**Modułowe biblioteki dla aplikacji Spring Boot**

Cache, dane, zdarzenia, wyszukiwanie i SSE w jednym zestawie bibliotek.

[**Dokumentacja**](https://knosero.github.io/jcube/) · [Pierwsze kroki](https://knosero.github.io/jcube/getting-started/) · [Biblioteki](https://knosero.github.io/jcube/getting-started/project-map) · [Wydania](https://github.com/KNOSERO/jcube/releases)

[![CI](https://github.com/KNOSERO/jcube/actions/workflows/ci.yml/badge.svg)](https://github.com/KNOSERO/jcube/actions/workflows/ci.yml)
[![Dokumentacja](https://github.com/KNOSERO/jcube/actions/workflows/pages.yml/badge.svg)](https://github.com/KNOSERO/jcube/actions/workflows/pages.yml)
[![Licencja MIT](https://img.shields.io/badge/licencja-MIT-blue.svg)](LICENSE)

</div>

## Szybki start

JCube wymaga JDK 21. Dodaj BOM i wybraną bibliotekę do aplikacji Spring Boot.

~~~kotlin
dependencies {
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    implementation("com.ravcube.jcube.lib.cache:api")
}
~~~

Zastąp `1.2.3` wersją wydania JCube. Obecnie wydania są publikowane w GitHub Packages. Konfigurację dostępu, Gradle i Maven znajdziesz w [instrukcji instalacji](https://knosero.github.io/jcube/getting-started/). Maven Central umożliwia pobieranie bez tokena po opublikowaniu tam wydania.

Następnie zaimportuj konfigurację biblioteki w Spring.

~~~java
import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(CacheApiConfiguration.class)
class JcubeConfiguration {}
~~~

[Przykład użycia Cache](https://knosero.github.io/jcube/libraries/cache) pokazuje też konfigurację Redis.

## Biblioteki

| Potrzeba | Przewodnik |
| --- | --- |
| Repozytoria i widoki JPA | [Data](https://knosero.github.io/jcube/libraries/data) |
| Cache lokalny i Redis | [Cache](https://knosero.github.io/jcube/libraries/cache) |
| Zdarzenia, Kafka i trwała publikacja | [Event](https://knosero.github.io/jcube/libraries/event) · [Outbox](https://knosero.github.io/jcube/libraries/outbox) |
| Wyszukiwanie w Elasticsearch | [Search](https://knosero.github.io/jcube/libraries/search) |
| SSE i komunikacja między instancjami | [Stream](https://knosero.github.io/jcube/libraries/stream) · [Pub/Sub](https://knosero.github.io/jcube/libraries/pubsub) |
| Logowanie i ochrona przed duplikatami | [Logger](https://knosero.github.io/jcube/libraries/logger) · [Idempotency](https://knosero.github.io/jcube/libraries/idempotency) |
| Bezpieczeństwo i wykrywanie usług | [Security](https://knosero.github.io/jcube/libraries/security) · [Eureka](https://knosero.github.io/jcube/libraries/eureka) |
| Odporność integracji | [Fault Tolerance](https://knosero.github.io/jcube/libraries/fault-tolerance) |
| Testy z kontenerami | [Moduły testowe](https://knosero.github.io/jcube/test-modules/) |

Więcej informacji o profilach i wspieranych wersjach znajdziesz w [przewodniku konfiguracji](https://knosero.github.io/jcube/getting-started/configuration) i [macierzy Spring](https://knosero.github.io/jcube/getting-started/versions).

## Uruchomienie lokalne

Potrzebujesz JDK 21 oraz działającego Dockera lub Podmana do testów integracyjnych i dokumentacji.

### Windows · PowerShell

~~~powershell
.\gradlew.bat check
.\gradlew.bat doc-dev
~~~

### Linux i macOS

~~~bash
./gradlew check
./gradlew doc-dev
~~~

Dokumentacja lokalna jest dostępna pod adresem [http://127.0.0.1:3000](http://127.0.0.1:3000).

### Pozostałe polecenia

| Zadanie | Windows | Linux i macOS |
| --- | --- | --- |
| Zbuduj biblioteki | `.\gradlew.bat assemble` | `./gradlew assemble` |
| Sprawdź strukturę bibliotek | `.\gradlew.bat :lib:verifyLibraryStructure` | `./gradlew :lib:verifyLibraryStructure` |
| Zbuduj dokumentację | `.\gradlew.bat doc-build` | `./gradlew doc-build` |

Wynik budowy dokumentacji znajdziesz w `docs-site/build/`.

## Struktura repozytorium

- [lib](lib) — biblioteki produkcyjne.
- [bom](bom) — wspólne wersje artefaktów JCube.
- [test](test) — publikowane moduły testowe.
- [docs](docs) — źródła dokumentacji publicznej.
- [knowledge](knowledge/wiki/index.md) — szczegóły techniczne i decyzje projektowe.

## Licencja

Projekt udostępniono na licencji [MIT](LICENSE).
