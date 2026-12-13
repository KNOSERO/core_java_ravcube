# Baza wiedzy

To lokalna, wersjonowana wiki utrzymywana przez agenta Codex. Zawiera syntezę
zaimportowanego tekstu o bazach wiedzy LLM oraz wiedzę o repozytorium,
potwierdzaną w kodzie i dokumentacji. Zasady automatycznej obsługi określa
[AGENTS.md](AGENTS.md).

## Dodawanie źródła

1. Skopiuj lub zapisz źródło do `knowledge/sources/inbox/`. Obsługiwane są
   formaty, które agent potrafi odczytać w danej sesji; nieczytelne materiały
   zostaną zgłoszone zamiast oznaczone jako przetworzone.
2. Przy najbliższej pracy Codex w tym repozytorium agent sprawdzi inbox,
   opracuje nowe pliki, zaktualizuje wiki, indeks i dziennik.
3. Możesz też wydać polecenie: „Przetwórz źródła z knowledge/sources/inbox”.

Oryginały w inboxie pozostają nietknięte. Notatki i syntezy trafiają do
`wiki/`. Dla wiedzy o repozytorium agent odsyła do aktualnego kodu,
dokumentacji i testów; dla nowych dziedzin nie rozszerza samodzielnie zakresu
bazy.

## Pytania i przeglądy

- Pytanie: „Odpowiedz na podstawie bazy wiedzy i podaj ścieżki źródeł”.
- Zapis: „Zapisz tę syntezę w bazie wiedzy i zaktualizuj indeks”.
- Przegląd: „Zrób przegląd bazy wiedzy: sprzeczności, nieaktualne strony,
  osierocone strony i brakujące odnośniki”.

Indeks: [wiki/index.md](wiki/index.md). Historia zmian: [wiki/log.md](wiki/log.md).

## Kiedy źródło zostanie przetworzone

Repozytorium konfiguruje automatyczne opracowanie przez Codex podczas jego
następnej pracy w tym repozytorium. Codex nie obserwuje katalogu w tle, gdy nie
ma aktywnej sesji. Pełne przetwarzanie bez aktywnej sesji wymaga osobnego
lokalnego procesu, skonfigurowanego konta Codex i jawnej decyzji o uruchamianiu
modelu dla każdego nowego pliku.
