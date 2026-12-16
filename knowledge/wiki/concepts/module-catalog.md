---
type: concept
title: "Katalog modułów repozytorium"
updated: "2026-12-13"
source_count: 4
tags: [modules, Gradle]
---

# Katalog modułów repozytorium

Poniższa lista pochodzi z `settings.gradle.kts`; opisy obowiązków wynikają z
mapy projektu i publicznych przewodników. Gdy przewodnik i konfiguracja Gradle
się różnią, potwierdź stan w kodzie builda oraz module.

## Biblioteki produkcyjne

| Rodzina / moduł | Rola |
| --- | --- |
| `lib:common` | Małe, niezależne od frameworków narzędzia współdzielone. |
| `lib:cache:common` | Neutralny kontrakt przechowywania w cache. |
| `lib:cache:api` | Kontrakty Cache bez implementacji. |
| `lib:cache:core` | Implementacje pamięciowe i Redis; eksportuje API i common. |
| `lib:pubsub:common` | Neutralne kontrakty publishera i handlera wiadomości. |
| `lib:pubsub:api` | Fasada Pub/Sub dołączająca implementację Redis. |
| `lib:pubsub:core` | Adapter Redis Pub/Sub dla publikacji i subskrypcji. |
| `lib:idempotency:core` | Idempotencja żądań Spring MVC. |
| `lib:data:common` | Neutralny kontrakt encji `EntityClass`. |
| `lib:data:api` | Repozytoria, serwis bazowy i konfiguracja Blaze dla aplikacji. |
| `lib:data:core` | Fabryka repozytoriów i obsługa zapytań Blaze. |
| `lib:search:api` | Publiczne kontrakty zapytań i repozytorium wyszukiwania. |
| `lib:search:core` | Implementacja repozytorium Elasticsearch i konfiguracja Spring; eksportuje API. |
| `lib:event:common` | Neutralne kontrakty zdarzeń. |
| `lib:event:api` | Fasada oraz publiczne klasy `Default...Publisher` i `Default...Listener`. |
| `lib:event:core` | Routing, adaptery i abstrakcyjne bazy publisherów używane przez API. |
| `lib:outbox:common` | Kontrakt writer’a outbox. |
| `lib:outbox:api` | Konfiguracja fasady PostgreSQL outbox. |
| `lib:outbox:core` | Encje i repozytoria JPA oraz recovery dla Debezium CDC; korzysta z `lib:data`. |
| `lib:stream:common` | Neutralny kontrakt powiadomienia o odświeżeniu i port publikacji. |
| `lib:stream:api` | Fasada Stream dołączająca implementację. |
| `lib:stream:core` | SSE, HTTP, Redis Pub/Sub i subskrypcje. |
| `lib:security:api` | Kontrakt klienta Keycloak. |
| `lib:security:core` | SecurityContext i integracja Spring Security/Keycloak; eksportuje API. |
| `lib:eureka:api` | Publiczne kontrakty i typy klienta Eureka. |
| `lib:eureka:core` | Integracja Eureka; eksportuje API. |
| `lib:fault-tolerance:core` | Domyślna konfiguracja CircuitBreaker/Resilience4j. |
| `lib:logger:common` | Neutralne kontrakty `Logger` i `LoggerFactory`. |
| `lib:logger:api` | Kontrakty Logger bez implementacji. |
| `lib:logger:core` | Implementacja Spring Commons Logging; eksportuje API i common. |

`cache`, `pubsub`, `event`, `logger` i `stream` mają neutralne kontrakty w `common`,
fasadę `api` zależną przez `implementation` od własnego `core` oraz implementację
w `core` zależną od `common`. `search`, `security` i
`eureka` mają dwa moduły API/core, gdzie `core` eksportuje API. `idempotency:core`, `fault-tolerance:core`,
`data` ma warstwy `api/common/core`, a `common` jest modułem skupionym. `outbox` jest osobną rodziną
`api/common/core` obok `event`. Dla każdej rodziny sprawdź jej
przewodnik, bo same nazwy modułów nie określają dokładnego sposobu konfiguracji.

## Współdzielone moduły testowe

| Moduł | Zastosowanie |
| --- | --- |
| `test:common` | Wspólna infrastruktura kontenerów i rejestracja właściwości. |
| `test:awaitility` | Oczekiwanie na obserwowalne warunki asynchroniczne. |
| `test:redis` | Prawdziwy Redis. |
| `test:kafka` | Prawdziwy broker Kafka. |
| `test:postgresql` | Prawdziwy PostgreSQL. |
| `test:elasticsearch` | Prawdziwy Elasticsearch. |
| `test:keycloak` | Prawdziwy Keycloak. |
| `test:eureka` | Prawdziwa rejestracja i discovery Eureka. |

## Źródła

- [`settings.gradle.kts`](../../../settings.gradle.kts)
- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Indeks przewodników bibliotek](../../../docs/index.md)
- [Indeks modułów testowych](../../../docs/test-modules/index.md)
- [Przegląd repozytorium](../synthesis/repository-overview.md)
