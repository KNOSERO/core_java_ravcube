---
type: concept
title: "Strategia testowania i test-support"
updated: "2026-12-13"
source_count: 3
tags: [testing, Testcontainers]
---

# Strategia testowania i test-support

Testy są wykonywalnym kontraktem zachowania. Testują obserwowalne wyniki przez
publiczne granice i opisują scenariusz językiem domeny. Nie testują prywatnych
pól, metod, kolekcji ani przypadkowej liczby wywołań współpracowników.

## Dobierz test do granicy

- **Domena/aplikacja** — rzeczywiste obiekty i nazwane, deterministyczne fakes
  na stabilnych portach; bez Springa i transportu, gdy nie są przedmiotem testu.
- **HTTP/API** — rzeczywiste beany Spring i publiczny punkt wejścia. Dla granicy
  API używaj pełnego `@SpringBootTest` oraz MockMvc lub prawdziwego klienta,
  zamiast `@WebMvcTest` z mockami serwisów.
- **Adapter zewnętrzny** — moduł `test:*` i Testcontainers, gdy zachowanie
  usługi ma znaczenie: serializacja, połączenie, transakcja, retry lub routing.
- **Stream** — `stream:core` pokrywa zachowanie SSE bez HTTP/Kafka; `stream:api`
  sprawdza realny przepływ HTTP → EventPublisher → transakcja → Kafka → listener
  → SSE.

Mocki nie są domyślną metodą w testach API, HTTP, SSE, event, messaging,
persistence i cache. Nie używaj losowego `Thread.sleep`; dla zachowań
asynchronicznych dostępny jest `test:awaitility`.

## Wspólne moduły

`test:common` udostępnia infrastrukturę współdzielonych kontenerów.
`test:awaitility` udostępnia `Eventually` do czekania na sukces, asercję,
warunek lub wyjątek. Pozostałe moduły `test:*` startują odpowiednią prawdziwą
usługę i wstrzykują konfigurację do testu.

| Zależność | Użyj, gdy test obejmuje |
| --- | --- |
| `test:redis` | TTL, serializację Redis, atomowe operacje lub cache/idempotencję. |
| `test:kafka` | publikację, odbiór, nazwy topiców, nagłówki albo serializację. |
| `test:postgresql` | mapowania, migracje, zapytania SQL lub transakcje. |
| `test:elasticsearch` | indeksy, mapowania, nested queries lub realne wyszukiwanie. |
| `test:keycloak` | prawdziwe tokeny, odpowiedzi dostawcy i integrację filtrów. |
| `test:eureka` | rejestrację, discovery i integrację Feign/LoadBalancer. |

Aktywuj profil produkcyjny wraz ze stałą profilu testowego modułu. Nie kopiuj
konfiguracji kontenera do każdego testu. Nie uruchamiaj kontenera, jeśli
zachowanie da się udowodnić bez zewnętrznej usługi.

## Źródła

- [Zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Test Modules](../../../docs/test-modules/index.md)
- [Test common](../../../docs/test-modules/common.md)
- [Awaitility](../../../docs/test-modules/awaitility.md)
- [Stream](../../../docs/libraries/stream.md)
