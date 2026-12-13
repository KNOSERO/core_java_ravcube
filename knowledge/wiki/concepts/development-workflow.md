---
type: concept
title: "Proces rozwoju i dokumentacja"
updated: "2026-12-13"
source_count: 3
tags: [workflow, Gradle, documentation]
---

# Proces rozwoju i dokumentacja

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

## Źródła

- [Pełne zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Główny punkt wejścia](../../../AGENTS.md)
- [`settings.gradle.kts`](../../../settings.gradle.kts)
- [`build.gradle.kts`](../../../build.gradle.kts)
- [Dokumentacja i konfiguracja Docusaurusa](../../../docs-site/sidebars.js)
- [Getting Started](../../../docs/getting-started/index.md)
