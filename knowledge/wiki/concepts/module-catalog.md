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
| `lib:cache:api` | Kontrakt przechowywania w cache. |
| `lib:cache:core` | Implementacja pamięciowa i Redis. |
| `lib:idempotency:core` | Idempotencja żądań Spring MVC. |
| `lib:data` | Wspólne wzorce Spring Data JPA, QueryDSL i Entity Views. |
| `lib:search:api` | Kontrakty wyszukiwania. |
| `lib:search:core` | Integracja Elasticsearch i query helpers. |
| `lib:event:common` | Neutralne kontrakty zdarzeń. |
| `lib:event:core` | Routing lokalny, transakcje Spring i adapter Kafka. |
| `lib:event:api` | Fasada i eksportowany punkt wejścia Event. |
| `lib:stream:common` | Neutralny kontrakt powiadomienia o odświeżeniu. |
| `lib:stream:core` | SSE, subskrypcje, routing, limity i serializacja powiadomień. |
| `lib:stream:api` | Fasada Stream oraz wejścia HTTP i zdarzeniowe. |
| `lib:security:api` | Kontrakt kontekstu bezpieczeństwa i klienta Keycloak. |
| `lib:security:core` | Konfiguracja Spring Security i integracja Keycloak. |
| `lib:eureka:api` | Kontrakty integracji discovery. |
| `lib:eureka:core` | Integracja Eureka. |
| `lib:fault-tolerance:core` | Domyślna konfiguracja CircuitBreaker/Resilience4j. |
| `lib:logger:api` | Neutralne kontrakty `Logger` i `LoggerFactory`. |
| `lib:logger:core` | Domyślna implementacja przez Spring Commons Logging. |

`cache`, `search`, `security`, `eureka`, `event` i `stream` mają moduły API/core
(Event i Stream dodatkowo `common`). `idempotency:core`, `fault-tolerance:core`,
`data` i `common` są modułami skupionymi. `logger:api` i `logger:core` rozdzielają
kontrakt od implementacji. Dla każdej rodziny sprawdź jej przewodnik, bo same
nazwy modułów nie określają dokładnego sposobu konfiguracji.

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
