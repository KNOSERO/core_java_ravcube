# BOM i zgodność ze Springiem

## Publikacja

[BOM JCube](../../../bom/build.gradle.kts) obejmuje wszystkie publikowane
moduły `lib` i `test`. Wersja pochodzi z `releaseVersion`, tej samej właściwości,
której używa [publikacja wydania](../../../.github/workflows/release.yml).
Klient importuje `com.ravcube.jcube:bom` raz i dodaje artefakty bibliotek
bez wersji. Przykłady Gradle i Maven są w
[instrukcji instalacji](../../../docs/getting-started/index.md).

## Wersje Springa

[Główna konfiguracja Gradle](../../../build.gradle.kts) stosuje BOM Spring Boot
i Spring Cloud wyłącznie do kompilacji, uruchamiania i testów projektu.
Domyślne wersje są w [katalogu](../../../gradle/libs.versions.toml).
Właściwości `springBootVersion` i `springCloudVersion` pozwalają je zmienić.
Biblioteki Spring zarządzane przez BOM mają w katalogu współrzędne bez wersji.
Gradle publikuje zależności Spring bez przypięcia wersji w metadanych modułu.
POM Maven zawiera wersje awaryjne wymagane przez format POM. Aplikacja Maven
może je nadpisać przez własne `dependencyManagement`.

Wersję Spring Boot wybiera aplikacja. Spring Cloud należy dobrać według
[tabeli zgodności Spring Cloud](https://spring.io/projects/spring-cloud/).
Zwykły Gradle `platform` dopuszcza rozstrzyganie konfliktów wersji przez Gradle;
aplikacja może użyć `enforcedPlatform`, jeżeli wymaga dokładnego wyboru BOM.

## Weryfikacja

[CI](../../../.github/workflows/ci.yml) uruchamia `check` dla par
Boot 3.5.6 / Cloud 2025.0.1, Boot 4.1.3 / Cloud 2025.1.5 oraz
Boot 4.2.0 / Cloud 2026.0.0. Pełne `check` wszystkich trzech par przeszło lokalnie.
Konfiguracja kontenerów działa przez listener zdarzenia przygotowania
środowiska. Outbox rejestruje pakiety encji zgodnie z wersją Boot.
Kotlin kompiluje kod z poziomem języka i API 2.1. Testy RestAssured używają
Jacksona 2, a testy Elasticsearch wybierają obraz dla wersji Boot.

Integracja Blaze z Hibernate zależy od wersji Hibernate. [Data core](../../../lib/data/core/build.gradle.kts)
wybiera w testach integrację 6.2 dla Boot 3 i 7.2 dla Boot 4. Domyślna
publikacja Boot 4.2 zawiera integrację 7.2. Klient Boot 3 musi wykluczyć
`com.blazebit:blaze-persistence-integration-hibernate-7.2` ze wszystkich
ścieżek zależności i dodać `com.blazebit:blaze-persistence-integration-hibernate-6.2`
w wersji Blaze używanej przez JCube. Dla automatycznej konfiguracji Kafki
Boot 4 aplikacja potrzebuje modułu `org.springframework.boot:spring-boot-kafka`.

Idempotency korzysta z idempotency4j 0.2.0. Magazyn przechowuje identyfikator
dzierżawy w rekordzie cache, aby spóźnione żądanie nie mogło zakończyć
dzierżawy przejętej przez inne żądanie. Przy aktualizacji z 0.1.0 należy
opróżnić aktywne żądania i poczekać na wygaśnięcie starych wpisów cache przed
uruchomieniem nowej wersji. Publiczne metody magazynu przyjmują teraz
identyfikator dzierżawy.
Pełne testy Boot 3.4.0 i 3.4.12 przeszły wcześniej lokalnie.
Pary Boot 4 i Cloud dobrano według tabeli Spring Cloud oraz informacji
o wydaniach [2025.1.5](https://spring.io/blog/2026/11/20/spring-cloud-2025-1-5-has-been-released/)
i [2026.0.0](https://spring.io/blog/2026/11/20/spring-cloud-2026-0-0-has-been-released/).
[Skrypt](../../../scripts/verify-published-bom.sh) publikuje artefakty lokalnie,
sprawdza POM i kompiluje niezależnych klientów Gradle i Maven. Gradle sprawdza
również odczyt samych POM-ów. Skrypt porównuje wybraną wersję Spring Context
z BOM Spring Boot klienta.
Konsument Maven deklaruje bezpośrednio API Search i Security, ponieważ używa
ich konfiguracji Spring w tym samym źródle co konsument Gradle.

Inne pary można sprawdzić w ręcznym workflow
[Sprawdź zgodność Spring](../../../.github/workflows/spring-compatibility.yml)
lub lokalnie:

```powershell
.\gradlew.bat check '-PspringBootVersion=4.2.0' '-PspringCloudVersion=2026.0.0'
```

Testy integracyjne wymagają działającego Docker lub Podman.

GitHub Actions korzysta najpierw z lustra Maven Central w Google Cloud Storage,
aby ograniczyć błędy HTTP 429. [Konfiguracja wtyczek](../../../settings.gradle.kts)
obejmuje też zależności wtyczki Kotlin. Gradle ma skonfigurowane Maven Central
jako repozytorium zapasowe. Weryfikacja Maven używa
[ustawień CI](../../../gradle/ci-maven-settings.xml).
