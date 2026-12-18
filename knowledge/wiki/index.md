# Indeks bazy wiedzy

Wiki obejmuje dwa powiązane tematy: wzorzec osobistej bazy wiedzy utrzymywanej
przez LLM oraz repozytorium `jcube`. Strony projektu opierają się
bezpośrednio na aktualnym kodzie i dokumentacji; strony o wzorcu cytują
[zaimportowany tekst źródłowy](sources/llm-maintained-knowledge-bases.md).

## Synteza

- [Wiki utrzymywana przez LLM](synthesis/llm-maintained-knowledge-base.md) —
  główna idea, podział pracy człowieka i agenta oraz zasady budowy.
- [Pytania projektowe do rozstrzygnięcia](synthesis/design-questions.md) —
  wybory zależne od tematu, źródeł, skali i preferowanego nadzoru.
- [Przegląd repozytorium](synthesis/repository-overview.md) — cel projektu,
  obszary odpowiedzialności i wejścia do dokumentacji.

## Pojęcia i procesy

- [Trzy warstwy bazy](concepts/three-layer-architecture.md) — źródła, wiki i
  schemat instrukcji.
- [Import źródeł i pochodzenie twierdzeń](concepts/ingestion-and-provenance.md)
  — przepływ pracy, cytowanie, konflikty i niezmienność źródeł.
- [Pytania i kumulowanie wiedzy](concepts/query-and-compounding.md) — synteza
  odpowiedzi oraz zapisywanie wartościowych wyników.
- [Przegląd kondycji wiki](concepts/wiki-health.md) — aktualność, osierocone
  strony, spójność i luki badawcze.
- [Nawigacja i narzędzia](concepts/navigation-and-tools.md) — indeks, dziennik,
  Obsidian, wyszukiwanie i opcjonalne formaty wyjściowe.
- [Katalog modułów](concepts/module-catalog.md) — moduły produkcyjne i testowe
  na podstawie konfiguracji Gradle, w tym warstwy Data.
- [Możliwości bibliotek](concepts/library-capabilities.md) — zakres każdej
  rodziny oraz odnośniki do jej przewodnika.
- [Konfiguracja bibliotek](concepts/library-configuration.md) — zachowanie,
  ustawienia i szczegóły integracji.
- [Szczegóły Event](concepts/event-reference.md) i
  [Stream](concepts/stream-reference.md) — przepływy, konfiguracja i
  [przewodnik komunikacji Event](../../docs/libraries/event/communication.md).
- [Konfiguracja modułów testowych](concepts/test-module-reference.md) — profile
  i kontenery.
- [Granice i zależności modułów](concepts/module-boundaries.md) — kontrakty w
  `common`/`api`, implementacje w `core` i kierunek zależności.
- [Zasady rozwoju repozytorium](concepts/repository-engineering-rules.md) —
  szczegółowe reguły inżynieryjne przeniesione z głównego `AGENTS.md`.
- [Testowanie i test-support](concepts/testing-strategy.md) — granice testów,
  wersje Testcontainers, integracje Redis/SSE oraz publikowane moduły `test:*`.
- [Rozwój i dokumentacja](concepts/development-workflow.md) — języki, Gradle, limity workerów CI i wydania, Mermaid i Pages z prefiksem,
  przestrzeń nazw, GitHub Actions, wydanie z `master`, publikację do GitHub Packages
  i Maven Central, ręczne wznowienie oraz Pages w workflow wydania.
- [BOM i zgodność ze Springiem](concepts/spring-compatibility.md) — publikacja
  wersji JCube, docelowy Boot 4.2, wsparcie Boot 3.5 i integracja Hibernate.
- [Granica Stream, Redis i SSE](concepts/stream-event-boundary.md) — refresh
  między instancjami, Redis Pub/Sub i dostarczanie SSE.
- [Trwała publikacja Event](concepts/event-outbox.md) — transakcyjny outbox
  PostgreSQL, rejestracja Debezium, testy przepływu Kafka, recovery i dostarczanie.

## Źródło wzorca LLM

- [Wzorzec osobistej bazy wiedzy utrzymywanej przez LLM](sources/llm-maintained-knowledge-bases.md)
  — streszczenie, tezy i ograniczenia tekstu wejściowego.

## Dziennik

- [Historia zmian bazy](log.md)
