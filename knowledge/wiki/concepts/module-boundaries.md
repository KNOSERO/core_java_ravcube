---
type: concept
title: "Granice i zależności modułów"
updated: "2026-12-13"
source_count: 2
tags: [architecture, modules, dependencies]
---

# Granice i zależności modułów

## Właścicielstwo warstw

- **`common`** — stabilne, neutralne kontrakty publiczne. W obrębie biblioteki
  nie zależy od `core` ani `api`; nie zawiera implementacji Spring, Kafka,
  HTTP, persistence lub innego transportu.
- **`core`** — logika implementacji i adaptery techniczne. Może zależeć od
  własnego `common`, ale nie od własnego `api` ani `core` innej biblioteki.
- **`api`** — punkt wejścia konsumenta, konfiguracja składająca implementację i
  eksportowane punkty rozszerzeń. Kierunek: `api -> core`, `api -> common`,
  `core -> common`.

Event i Stream są aktualnymi przykładami trójwarstwowej rodziny. Nie dziel
modułu mechanicznie: jedno- i dwumodułowe rodziny zachowują obecny kontrakt,
dopóki osobna migracja nie wprowadzi rzeczywistej warstwy `common` oraz punktu
kompozycji `api`.

## Zasady przy zmianie biblioteki

1. Zapisz krótko role `common`, `core`, `api` dla zmienianej rodziny (albo
   zaznacz, że dana rodzina nie ma wszystkich warstw).
2. Przed przeniesieniem typu publicznego wyszukaj importy produkcyjne i testowe.
3. Rozstrzygnij, czy typ jest kontraktem, implementacją, konfiguracją czy
   publicznym punktem rozszerzeń.
4. Zaktualizuj zależności Gradle przed kodem produkcyjnym.
5. Dodaj test granicy konsumenta w `api`, zależny tylko od modułu publicznego.
6. Uruchom `:lib:verifyLibraryStructure` przed testami modułów.

## Rozdzielenie dziedziny i infrastruktury

Reguły biznesowe należą do domeny, a HTTP, Kafka, SSE, Redis, JPA, Keycloak i
Eureka do adapterów. Kontroler i adapter tłumaczą wejście, a następnie
delegują. Biblioteki mają małe publiczne API; unikaj dublowania współdzielonych
kontraktów i przenikania frameworków do warstw neutralnych.

## Logging jako przykład granicy

Współdzielone biblioteki korzystają z `lib:logger:api`; implementacja należy do
`lib:logger:core` i jest jawnie składana w konfiguracji. Nie importuj
bezpośrednio SLF4J, Logback ani Commons Logging do kodu domenowego i bibliotek
reusable. Loguj kontekst techniczny i błędy, bez payloadów, tokenów i nagłówków
autoryzacyjnych.

## Źródła

- [Zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Event](../../../docs/libraries/event.md)
- [Przegląd repozytorium](../synthesis/repository-overview.md)
