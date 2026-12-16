---
type: synthesis
title: "Przegląd repozytorium core_java_ravcube"
updated: "2026-12-13"
source_count: 5
tags: [repository, Java, Kotlin, Spring]
---

# Przegląd repozytorium `core_java_ravcube`

## Cel repozytorium

To wielomodułowy projekt Gradle z bibliotekami Java i Kotlin. Dostarcza
wielokrotnie używane integracje Spring, wsparcie infrastruktury oraz moduły
ułatwiające testy integracyjne. Główne możliwości to cache, idempotencja,
persistence/JPA, wyszukiwanie, zdarzenia, strumienie SSE, bezpieczeństwo,
service discovery, fault tolerance i logging.

## Główne katalogi

- `lib/` — biblioteki produkcyjne.
- `test/` — współdzielone moduły testowe, w tym konfiguracja Testcontainers.
- `docs/` — publiczne przewodniki Markdown.
- `docs-site/` — konfiguracja i wynikowa strona Docusaurus.
- `scripts/` — skrypty wspierające lokalne zadania, m.in. dokumentację.
- `AGENTS.md` — skrócony punkt wejścia dla agentów; szczegółowe zasady rozwoju
  są w wiki.

## Jak wybierać bibliotekę

Zacznij od [mapy projektu](../../../docs/getting-started/project-map.md),
następnie czytaj przewodnik odpowiedniej biblioteki w
[`docs/libraries/`](../../../docs/libraries/). Zależności i rzeczywistą listę
modułów potwierdzaj w [`settings.gradle.kts`](../../../settings.gradle.kts).
Szczegóły implementacji oraz zachowania sprawdzaj w kodzie i testach danego
modułu.

## Granice warstw

`common` utrzymuje neutralne, stabilne kontrakty, `core` implementuje
zachowanie i adaptery techniczne, a `api` składa warstwy dla aplikacji
korzystającej z biblioteki. Nie każda biblioteka ma wszystkie trzy warstwy;
istnieją również moduły jedno- i dwuwarstwowe. Szczegóły opisuje
[polityka granic](../concepts/module-boundaries.md).

## Ważne obserwacje

- Cache, Event, Logger i Stream rozdzielają neutralne kontrakty (`common`),
  publiczne kontrakty (`api`) i implementacje (`core`). Moduły `core` eksportują
  kontrakty; `api` nie zależy od `core`.
- Search umieszcza publiczne kontrakty zależne od Elasticsearch w `api`, a
  repozytorium i konfigurację w `core`, które eksportuje API.

## Powiązane strony

- [Katalog modułów](../concepts/module-catalog.md)
- [Granice modułów](../concepts/module-boundaries.md)
- [Strategia testów](../concepts/testing-strategy.md)
- [Rozwój i dokumentacja](../concepts/development-workflow.md)
- [Publiczny indeks dokumentacji](../../../docs/index.md)
