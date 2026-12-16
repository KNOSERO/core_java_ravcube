# BOM i zgodność ze Springiem

## Publikacja

[BOM JCube](../../../bom/build.gradle.kts) obejmuje wszystkie publikowane
moduły `lib`. Wersja pochodzi z `releaseVersion`, tej samej właściwości,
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

[CI](../../../.github/workflows/ci.yml) uruchamia pełne `check` dla par
Boot 3.4.0 / Cloud 2024.0.0, Boot 3.4.12 / Cloud 2024.0.3 oraz
Boot 3.5.6 / Cloud 2025.0.1. Wszystkie trzy przeszły lokalnie z Podmanem.
To zweryfikowane punkty zgodności projektu, nie gwarancja każdego wydania
pomiędzy nimi ani deklaracja wsparcia producenta Spring.
W tabeli Spring Cloud sprawdzonej 2026-12-16 linie 2024.0.x i 2025.0.x
mają oznaczenie końca wsparcia producenta.
[Skrypt](../../../scripts/verify-published-bom.sh) publikuje artefakty lokalnie,
sprawdza POM i kompiluje niezależnych klientów Gradle i Maven. Gradle sprawdza
również odczyt samych POM-ów. Skrypt porównuje wybraną wersję Spring Context
z BOM Spring Boot klienta.

Inne pary można sprawdzić w ręcznym workflow
[Sprawdź zgodność Spring](../../../.github/workflows/spring-compatibility.yml)
lub lokalnie:

```powershell
.\gradlew.bat check '-PspringBootVersion=3.4.12' '-PspringCloudVersion=2024.0.3'
```

Testy integracyjne wymagają działającego Docker lub Podman.
