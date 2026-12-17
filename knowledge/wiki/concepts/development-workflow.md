---
type: concept
title: "Proces rozwoju i dokumentacja"
updated: "2026-12-16"
source_count: 3
tags: [workflow, Gradle, documentation]
---

# Proces rozwoju i dokumentacja

[README](../../../README.md) prowadzi do publicznej dokumentacji, pokazuje
pierwszą zależność i podaje polecenia lokalne dla Windows, Linux i macOS.

## Zmiana biblioteki

Przed edycją sprawdź moduł, istniejące rozszerzenia, publiczne importy i testy.
Najpierw pokaż zamierzoną granicę w zależnościach Gradle, a następnie zmieniaj
kod. Dla bibliotek wykonaj kolejno kontrolę struktury, najwęższe testy i
szersze `check`. Nie kończ zmiany z czerwoną kontrolą granic lub testami.

## Wybór języka

Kod domenowy jest domyślnie w Kotlinie. Java jest właściwa dla bibliotek
integracyjnych Spring, adapterów niskiego poziomu, API wymagających szerokiej
interoperacyjności lub zgodności z istniejącym modułem Java. Uzasadnij wybór
Javy dla nowego zachowania domenowego.

## Moduły Gradle

Używaj dokładnych ścieżek `:lib:*` i `:test:*` z
[`settings.gradle.kts`](../../../settings.gradle.kts). Kontrola struktury
modułów jest dostępna jako `:lib:verifyLibraryStructure` i jest również częścią
`check` bibliotek.

[`lib/build.gradle.kts`](../../../lib/build.gradle.kts) ustawia wspólne
parametry i testy bibliotek. [Kontrola struktury](../../../gradle/library-structure.gradle.kts)
oraz [publikacja Maven](../../../gradle/library-publishing.gradle.kts) mają
osobne skrypty. Skrypt publikacji jest stosowany do modułów `java-library`.

## Dokumentacja publiczna

Przewodniki są w `docs/`, a nawigacja w `docs-site/sidebars.js`. Biblioteki
opisuj w `docs/libraries/`, moduły testowe w `docs/test-modules/`, a orientację
w `docs/getting-started/`. Przy zmianie strony aktualizuj sidebar. Używaj
rzeczywistych nazw modułów, pakietów, właściwości, endpointów, beanów i zdarzeń.
Publiczny przewodnik opisuje użycie; szczegółowe reguły architektury znajdują
się w [zasadach rozwoju repozytorium](repository-engineering-rules.md). Główny
`AGENTS.md` pozostaje krótkim punktem wejścia.

## Strona Docusaurus

W repozytorium są zadania Gradle `doc-build` i `doc-dev`. Konfiguracja uruchamia
skrypt PowerShell na Windows oraz Bash na pozostałych platformach. Narzędzia
dokumentacji działają w Dockerze lub Podmanie; wynik builda trafia do
`docs-site/build/`. Domyślny port serwera developerskiego to `3000`, można go
zmienić przez `-PdocsPort=...`.

## GitHub Actions

[CI](../../../.github/workflows/ci.yml) uruchamia `check` na PR-ach
na Javie 21 dla dwóch par Spring Boot i Cloud. Sprawdza też opublikowany
BOM JCube w niezależnych projektach Gradle i Maven. Testy integracyjne korzystają z Dockera
dostępnego na runnerze Ubuntu.
Podsumowanie przebiegu zawiera wynik `check` oraz liczbę testów zaliczonych,
niezaliczonych i pominiętych z raportów JUnit XML.
Skrypt [Gradle w CI](../../../scripts/ci-gradle.sh) ponawia build maksymalnie
trzy razy po odpowiedzi serwera 429, 502, 503 lub 504. Pozostałe błędy kończą
zadanie od razu. Ten sam skrypt działa przy budowaniu wydania.

[Tagowanie](../../../.github/workflows/tag.yml) rozpoznaje merge PR na podstawie
commitu i API GitHub. Od ostatniego tagu `vMAJOR.MINOR.PATCH` merge do
`develop` zwiększa MINOR, a do `master` MAJOR. Pozostałe składowe są zerowane.
Bez istniejącego tagu punktem odniesienia jest `1.0.0`. Wydania z `develop`
mają oznaczenie prerelease. Bezpośrednie pushe bez merge PR nie tworzą tagu.

[Wydanie](../../../.github/workflows/release.yml) buduje commit wskazany przez
tag, przekazuje wersję do Gradle jako `releaseVersion` i publikuje moduły
 `lib` i BOM do GitHub Packages oraz archiwum JAR-ów w GitHub Release. Grupa Maven bibliotek produkcyjnych
ma postać `com.ravcube.jcube.lib.<rodzina>`, a identyfikator artefaktu odpowiada
modułowi. Moduły bez rodziny używają `com.ravcube.jcube.lib`. Tag wypchnięty ręcznie
również uruchamia build.

Pakiety kodu bibliotek i modułów testowych zaczynają się od
`com.ravcube.jcube`. Zmiana przestrzeni nazw wymaga aktualizacji importów oraz
metadanych Spring i konfiguracji zaufanych pakietów Kafka.

Konfiguracja konsumenta Maven znajduje się w
[Getting Started](../../../docs/getting-started/index.md). Przewodnik pokazuje
publiczny Maven Central i zaznacza, że obecny workflow publikuje wyłącznie do
GitHub Packages. Pobieranie z Central wymaga wcześniejszej publikacji wydania
w tym repozytorium. Publikacja do GitHub Packages wymaga
`packages: write` dla tokenu workflow. Lokalną publikację można zweryfikować
przez `publishToMavenLocal` z parametrem `-PreleaseVersion=1.2.3`.

[Pages](../../../.github/workflows/pages.yml) buduje Docusaurus po zmianach
dokumentacji na `master`. W ustawieniach repozytorium źródłem Pages musi być
GitHub Actions. Workflow pobiera ścieżkę bazową z konfiguracji Pages.
Dla repozytorium `KNOSERO/jcube` domyślny adres to
`https://knosero.github.io/jcube/`.

## Źródła

- [Pełne zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Główny punkt wejścia](../../../AGENTS.md)
- [`settings.gradle.kts`](../../../settings.gradle.kts)
- [`build.gradle.kts`](../../../build.gradle.kts)
- [Dokumentacja i konfiguracja Docusaurusa](../../../docs-site/sidebars.js)
- [Getting Started](../../../docs/getting-started/index.md)
