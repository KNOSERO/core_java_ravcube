---
type: concept
title: "Granica Event i Stream"
updated: "2026-12-13"
source_count: 3
tags: [event, stream, Kafka, SSE]
---

# Granica Event i Stream

Event dostarcza typowane zdarzenia lokalnie lub przez Kafka, zwykle po
zakończeniu transakcji. Stream używa Event/Kafka do rozgłaszania lekkich
powiadomień o zmianie zasobu do instancji, które utrzymują lokalne połączenia
SSE.

## Właścicielstwo modułów

- `stream:common` — neutralny kontrakt odświeżenia: nazwa zasobu, ID zasobu i
  wersja źródłowa.
- `stream:core` — subskrypcje SSE, routing, limity, kolejki, cleanup i
  serializacja powiadomień.
- `stream:api` — publiczna konfiguracja, HTTP controller i wejście zdarzeniowe.
- `event:common` — neutralne kontrakty `DomainEvent`, `@Topic` i
  `EventPublisher`.
- `event:core` — implementacja publishera, routing, granica transakcji Spring
  i adapter Kafka.
- `event:api` — kompozycja i publiczna powierzchnia dla konsumenta.

## Przepływ od zmiany do klienta

```mermaid
sequenceDiagram
  participant HTTP as HTTP/API
  participant E as EventPublisher
  participant TX as Transakcja Spring
  participant K as Kafka
  participant P as Pod serwisu
  participant SSE as Lokalny registry SSE
  participant C as Klient SSE
  HTTP->>E: zgłoszenie refreshu bez payloadu biznesowego
  E->>TX: publikacja w transakcji
  TX-->>K: AFTER_COMMIT
  K-->>P: osobna grupa konsumenta poda
  P->>SSE: dopasuj resourceName, resourceId, version
  SSE-->>C: powiadomienie o odświeżeniu
```

Refresh jest usługowym powiadomieniem, nie historią zdarzeń ani kopią stanu.
Klient pobiera aktualny stan przez REST. Każdy pod tej samej usługi ma własną
grupę konsumencką, aby każdy lokalny registry SSE otrzymał refresh. Pozostałe
typy Event zachowują dotychczasowe routing i grupy.

## Zachowanie Stream istotne dla integracji

- Nie wysyła initial snapshotu.
- Heartbeat jest komentarzem SSE.
- Wersja zasobu jest monotoniczna dla pary nazwa/ID; starsza lub równa wersja
  jest pomijana.
- Limity subskrypcji i kolejki są lokalne dla instancji; przepełnienie może
  zamknąć wolną subskrypcję.
- Publikacja po commit jest best-effort; po reconnect klient odczytuje REST.
- Test API obejmuje HTTP, prawdziwą granicę transakcji, Kafka Testcontainer,
  listener i klienta SSE; testy `stream:core` nie obejmują tych adapterów.

## Źródła

- [Stream](../../../docs/libraries/stream.md)
- [Event](../../../docs/libraries/event.md)
- [Granice modułów](module-boundaries.md)
- [Zasady Stream/Event](repository-engineering-rules.md)
