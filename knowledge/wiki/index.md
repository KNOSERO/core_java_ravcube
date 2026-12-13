# Indeks bazy wiedzy

Wiki obejmuje dwa powiązane tematy: wzorzec osobistej bazy wiedzy utrzymywanej
przez LLM oraz repozytorium `core_java_ravcube`. Strony projektu opierają się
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
  na podstawie konfiguracji Gradle.
- [Możliwości bibliotek](concepts/library-capabilities.md) — zakres każdej
  rodziny oraz odnośniki do jej przewodnika.
- [Granice i zależności modułów](concepts/module-boundaries.md) — role
  `common`, `core`, `api` oraz zasady zmian bibliotek.
- [Zasady rozwoju repozytorium](concepts/repository-engineering-rules.md) —
  szczegółowe reguły inżynieryjne przeniesione z głównego `AGENTS.md`.
- [Testowanie i test-support](concepts/testing-strategy.md) — granice testów,
  Testcontainers i moduły `test:*`.
- [Rozwój i dokumentacja](concepts/development-workflow.md) — języki, kontrola
  struktury, Gradle i strona Docusaurus.
- [Granica Event i Stream](concepts/stream-event-boundary.md) — zdarzenia,
  Kafka, powiadomienia SSE i granice modułów.

## Źródło wzorca LLM

- [Wzorzec osobistej bazy wiedzy utrzymywanej przez LLM](sources/llm-maintained-knowledge-bases.md)
  — streszczenie, tezy i ograniczenia tekstu wejściowego.

## Dziennik

- [Historia zmian bazy](log.md)
