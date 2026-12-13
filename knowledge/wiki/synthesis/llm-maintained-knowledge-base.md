---
type: synthesis
title: "Wiki utrzymywana przez LLM"
updated: "2026-12-13"
source_count: 1
tags: [LLM, knowledge-base]
---

# Wiki utrzymywana przez LLM

## Teza

Najważniejszą zmianą względem prostego RAG jest trwała synteza. Zamiast za
każdym pytaniem ponownie odnajdywać i składać te same fragmenty dokumentów,
agent przetwarza wiedzę przy przybyciu źródeł i utrzymuje powiązane strony.
Późniejsze pytania zaczynają się od tego skumulowanego modelu tematu, który
nadal musi być sprawdzany w źródłach pierwotnych.

## Podział pracy

- **Człowiek** wybiera źródła, wyznacza kierunek, zadaje pytania i decyduje,
  które wnioski warto zachować.
- **Agent** streszcza materiały, porządkuje strony, utrzymuje odnośniki,
  rejestruje rozbieżności i wykonuje rutynowe przeglądy.
- **Wiki** jest wspólnym, wersjonowanym artefaktem do czytania i dalszego
  rozwijania.

## Zasady działania

1. Zachowuj źródła oddzielnie i nie zmieniaj ich podczas opracowania.
2. Przy imporcie twórz stronę źródłową, ale także aktualizuj istniejącą syntezę.
3. Przechowuj pochodzenie twierdzeń i pokazuj konflikty zamiast je wygładzać.
4. Używaj prostego indeksu i dziennika, aby odnajdywać treści oraz rozumieć
   historię zmian.
5. Zapisuj ponownie użyteczne wyniki pytań, ale nie zamieniaj każdej odpowiedzi
   w stronę wiki.
6. Rozwijaj schemat instrukcji razem z użytkownikiem, gdy praktyka ujawni
   lepsze konwencje.

## Co z tego wynika

Ta metoda przesuwa wysiłek z każdorazowego wyszukiwania na kontrolowane
utrzymanie wiedzy. Wartość powstaje z relacji między źródłami, syntezą i
pytaniami, a nie z samych streszczeń. Żeby system był wiarygodny, strony
syntetyczne muszą zachować odnośniki do materiału pierwotnego, a niepewność
powinna być widoczna.

## Granice wniosku

To wzorzec organizacji pracy, nie kompletny system wykonawczy. Sam plik
instrukcji nie uruchamia agenta w tle ani nie gwarantuje, że źródło zostanie
opracowane natychmiast po zapisaniu. Zakres automatyzacji zależy od środowiska
agenta.

## Źródła i powiązania

- Źródło: [A pattern for building personal knowledge bases using LLMs](../sources/llm-maintained-knowledge-bases.md)
- [Trzy warstwy bazy](../concepts/three-layer-architecture.md)
- [Import i pochodzenie twierdzeń](../concepts/ingestion-and-provenance.md)
- [Pytania i kumulowanie wiedzy](../concepts/query-and-compounding.md)
