---
type: source
title: "A pattern for building personal knowledge bases using LLMs"
source_file: "sources/inbox/llm-maintained-knowledge-bases.txt"
source_date: "unknown"
processed: "2026-12-13"
tags: [LLM, knowledge-base, workflow]
---

# Wzorzec budowania osobistych baz wiedzy z użyciem LLM

## Streszczenie

Tekst proponuje wiki w Markdownie jako trwałą warstwę pośrednią między
oryginalnymi materiałami a pytaniami użytkownika. Agent nie ogranicza się do
wyszukiwania fragmentów w surowych dokumentach: przy każdym imporcie
opracowuje źródło, aktualizuje powiązane strony, odnotowuje rozbieżności,
utrzymuje indeks oraz chronologię zmian. Z czasem powstaje skumulowana synteza,
która może być używana do odpowiedzi, a wartościowe odpowiedzi mogą wracać do
wiki.

## Najważniejsze tezy

- Trzy warstwy to niezmieniane źródła, wiki z Markdown-stronami oraz schemat
  instrukcji, który opisuje strukturę i procedury.
- Import źródła powinien integrować wiedzę z istniejącymi stronami, a nie tylko
  tworzyć niezależne streszczenie.
- Indeks służy do znajdowania stron; dziennik zapisuje, co i kiedy zmieniono.
- Odpowiedzi na pytania mogą stać się nowymi stronami, jeśli niosą trwałą
  syntezę, porównanie lub odkryte powiązanie.
- Okresowy przegląd wiki wykrywa sprzeczności, nieaktualne informacje,
  osierocone strony, braki i nowe pytania badawcze.
- Zakres, formaty, stopień nadzoru i narzędzia zależą od dziedziny oraz
  preferencji użytkownika. Proponowane narzędzia są opcjonalne.

## Proponowany przebieg

1. Użytkownik wybiera i zachowuje źródła.
2. Agent czyta jedno źródło lub partię źródeł i omawia kluczowe wnioski według
   preferowanego poziomu nadzoru.
3. Agent zapisuje stronę źródła, aktualizuje strony tematyczne i indeks oraz
   dopisuje wpis do dziennika.
4. Użytkownik zadaje pytania wobec wiki; agent wyszukuje odpowiednie strony,
   weryfikuje je w źródłach i syntetyzuje odpowiedź.
5. Trwałe wyniki pytań trafiają z powrotem do wiki.
6. Przeglądy okresowe sprawdzają zdrowie wiki i wskazują luki.

## Narzędzia wymienione w źródle

Autor omawia Obsidian, Obsidian Web Clipper, QMD, widok grafu, Marp,
Dataview oraz Git. To przykłady, nie wymagania. W tekście wspomniano także
lokalne pobieranie obrazów i osobne oglądanie ich przez model.

## Ograniczenia i niepewności

- Materiał opisuje wzorzec, a nie gotową implementację ani gwarancję, że agent
  pracuje bez aktywnej sesji.
- Podana skala „około 100 źródeł” jest osobistą obserwacją autora o ręcznym
  indeksie, nie formalnym limitem.
- Praktyki i możliwości wymienionych narzędzi nie zostały niezależnie
  zweryfikowane; opisują treść źródła.
- Tekst nie definiuje szczegółowego modelu uprawnień, retencji, prywatności,
  formatów importu ani automatycznego uruchamiania agenta.

## Powiązane strony

- [Główna synteza](../synthesis/llm-maintained-knowledge-base.md)
- [Trzy warstwy bazy](../concepts/three-layer-architecture.md)
- [Import i pochodzenie twierdzeń](../concepts/ingestion-and-provenance.md)
- [Oryginalny tekst](../../sources/inbox/llm-maintained-knowledge-bases.txt)
