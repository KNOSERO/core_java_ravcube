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

Wersja Mermaid jest przypięta w [package.json](../../../docs-site/package.json),
a zależności instalowane przez `npm ci` z
[pliku blokady](../../../docs-site/package-lock.json). Konfiguracja ładuje
`d3-transition` przed użyciem diagramów. Workflow Pages sprawdza renderowanie
diagramów Event i Stream oraz interakcję z węzłem w Chrome przez
[test przeglądarkowy](../../../scripts/tests/docs-mermaid-smoke.mjs).
Serwer testowy Pages otrzymuje ten sam `DOCS_BASE_URL` co build, aby działał
również pod prefiksem repozytorium.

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

CI uruchamia wersje Springa na osobnych runnerach. Każdy build używa
`--parallel --max-workers=4 --build-cache`, a wydanie używa limitu 8 workerów
dla GitHub Packages i Maven Central. Testy bibliotek nadal wykonują się
przy każdym sprawdzeniu. Dokumentacja działa w osobnym zadaniu.

[Wydanie](../../../.github/workflows/release.yml) tworzy tag po pushu na
`release/MAJOR.MINOR.PATCH`. Tag wskazuje commit tej gałęzi. Każdy nowy commit
na gałęzi wydania może utworzyć kolejną wersję. Workflow wykonuje kolejno
zadania

1. Tworzy tag na commicie wydania. Skrypt wybiera kolejny MINOR w danej wersji
   MAJOR i zeruje PATCH. Dla nowego MAJOR tworzy `vMAJOR.0.0`.
2. Buduje tag, publikuje GitHub Packages i tworzy GitHub Release z archiwum JAR.
3. Wydanie zapisuje gotowe JAR-y, POM-y i metadane Maven Central jako artefakt
   GitHub Actions. Ręczne uruchomienie workflow na `master` z tagiem pobiera
   artefakt z udanego przebiegu dla tego commita, podpisuje pliki i wysyła
   pakiet do Central Portal bez uruchamiania Gradle.

Wersja Maven odpowiada tagowi bez prefiksu `v`. Push do `master` publikuje
dokumentację. Publikacja Central wymaga ręcznego uruchomienia. Przed ponowieniem
sprawdź stan wdrożenia w Central Portal.
Artefakty Actions mają ograniczony czas przechowywania. Po ich wygaśnięciu
trzeba ponowić przebieg wydania, aby przygotować artefakty.

Grupa Maven bibliotek produkcyjnych
ma postać `com.ravcube.jcube.lib.<rodzina>`, a identyfikator artefaktu odpowiada
modułowi. Moduły bez rodziny używają `com.ravcube.jcube.lib`. Tag wypchnięty ręcznie
nie uruchamia publikacji. Kolejność zadań jest widoczna w workflow, a szczegóły
obsługują [przygotowanie tagu](../../../scripts/prepare-release-tag.sh) i
[publikacja GitHub Release](../../../scripts/publish-github-release.sh).

Publikacja GitHub ponawia zadania po wybranych błędach sieciowych. Po błędzie
wysyłania do Central sprawdź stan wdrożenia w portalu przed ponowieniem.

Pakiety kodu bibliotek i modułów testowych zaczynają się od
`com.ravcube.jcube`. Zmiana przestrzeni nazw wymaga aktualizacji importów oraz
metadanych Spring i konfiguracji zaufanych pakietów Kafka.

Konfiguracja konsumenta Maven znajduje się w
[Getting Started](../../../docs/getting-started/index.md). Publikację do Central
konfiguruje [skrypt Gradle](../../../gradle/central-publishing.gradle).
W ustawieniach GitHub Actions dodaj sekrety `MAVEN_CENTRAL_USERNAME` i
`MAVEN_CENTRAL_PASSWORD` z tokenu Central Portal oraz `MAVEN_SIGNING_KEY`
z prywatnym kluczem GPG w formacie ASCII i `MAVEN_SIGNING_PASSWORD` z hasłem
klucza (może być puste). Przestrzeń `com.ravcube` musi być zweryfikowana w
Central Portal, a klucz publiczny udostępniony do weryfikacji podpisów.
Po błędzie publikacji sprawdź stan wdrożenia w Central Portal przed ponowieniem
zadania. Opublikowanych wersji nie można nadpisać.
Publikacja do GitHub Packages wymaga
`packages: write` dla tokenu workflow. Lokalną publikację można zweryfikować
przez `publishToMavenLocal` z parametrem `-PreleaseVersion=1.2.3`.

[Wydanie](../../../.github/workflows/release.yml) zawiera zadania `docs_build`
i `docs_deploy`. Budują i publikują Docusaurus przy każdym pushu do `master`,
także gdy scalony PR nie zmienia dokumentacji. W ustawieniach repozytorium
źródłem Pages musi być GitHub Actions. Workflow pobiera ścieżkę bazową z Pages.
Dla repozytorium `KNOSERO/jcube` domyślny adres to
`https://knosero.github.io/jcube/`.

## Źródła

- [Pełne zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Główny punkt wejścia](../../../AGENTS.md)
- [`settings.gradle.kts`](../../../settings.gradle.kts)
- [`build.gradle.kts`](../../../build.gradle.kts)
- [Dokumentacja i konfiguracja Docusaurusa](../../../docs-site/sidebars.js)
- [Getting Started](../../../docs/getting-started/index.md)
