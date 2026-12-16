---
type: concept
title: "Nawigacja i narzędzia bazy wiedzy"
updated: "2026-12-13"
source_count: 1
tags: [index, log, search, tools]
---

# Nawigacja i narzędzia bazy wiedzy

## Indeks

`index.md` jest katalogiem treści: grupuje strony według kategorii, podaje link
i krótkie streszczenie. Agent czyta go jako punkt wejścia, po czym otwiera
wybrane strony. Przy umiarkowanej skali ręczny indeks może wystarczyć bez
infrastruktury wektorowej.

## Dziennik

`log.md` jest chronologią importów, pytań zapisanych jako syntezy i przeglądów.
Stały format wpisów ułatwia proste filtrowanie i sprawdzenie ostatnich zmian.
Nie zastępuje metadanych stron ani indeksu tematycznego.

## Wyszukiwanie i skala

Gdy wiki urośnie, można dodać lokalne wyszukiwanie tekstowe, hybrydowe lub
semantyczne. Źródło podaje QMD jako przykład lokalnego narzędzia z CLI i MCP.
Nie warto dodawać takiej warstwy przed realną potrzebą; na małą skalę agent może
szukać po indeksie i tekstach Markdown.

## Opcjonalne narzędzia z tekstu źródłowego

- **Obsidian** — przeglądanie stron i grafu powiązań.
- **Obsidian Web Clipper** — konwersja stron WWW do Markdown.
- **QMD** — lokalne wyszukiwanie po notatkach według opisu źródła.
- **Dataview** — generowanie tabel z metadanych YAML.
- **Marp** — slajdy w Markdownie.
- **Git** — wersjonowanie źródeł i wiki.
- **Lokalne załączniki obrazów** — zachowanie obrazów ze stron i osobna analiza
  wizualna przez model.

To przykłady opisane przez autora, nie zweryfikowane wymagania tej bazy.

## Źródła i powiązania

- [Tekst źródłowy](../sources/llm-maintained-knowledge-bases.md)
- [Przegląd kondycji wiki](wiki-health.md)
- [Pytania projektowe](../synthesis/design-questions.md)
