---
type: concept
title: "Trzy warstwy bazy wiedzy"
updated: "2026-12-13"
source_count: 1
tags: [sources, wiki, schema]
---

# Trzy warstwy bazy wiedzy

Wzorzec rozdziela materiał wejściowy, opracowaną wiedzę i reguły pracy agenta.

```mermaid
flowchart LR
  S[Źródła niezmienne] -->|czyta i cytuje| W[Wiki Markdown]
  R[Schemat i instrukcje] -->|definiują procedury| A[Agent LLM]
  A -->|opracowuje i aktualizuje| W
  U[Użytkownik] -->|wybiera, pyta, kieruje| A
  W -->|synteza i nawigacja| U
```

## Źródła

Oryginalne artykuły, notatki, prace, pliki danych, obrazy i inne materiały.
Pozostają niezmienione, aby wiki nie stała się jedyną kopią dowodu.

## Wiki

Markdown-strony z podsumowaniami, pojęciami, osobami/encjami, porównaniami,
przeglądem tematu i syntezami. Agent prowadzi od nich linki do źródeł i
aktualizuje je, gdy materiał wnosi nową wiedzę.

## Schemat

Dokument instrukcji agenta (np. `AGENTS.md`), który określa strukturę,
nazewnictwo, format stron, sposób importu, odpowiadania i przeglądu. Schemat
ewoluuje wraz z praktyką.

## Źródła i powiązania

- [Tekst źródłowy](../sources/llm-maintained-knowledge-bases.md)
- [Import źródeł i pochodzenie twierdzeń](ingestion-and-provenance.md)
- [Główna synteza](../synthesis/llm-maintained-knowledge-base.md)
