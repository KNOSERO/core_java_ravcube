---
type: concept
title: "Możliwości bibliotek"
updated: "2026-12-13"
source_count: 11
tags: [libraries, capabilities]
---

# Możliwości bibliotek

To katalog orientacyjny. [Szczegóły konfiguracji](library-configuration.md)
i opisy przepływów znajdują się w bazie wiedzy. Publiczne przewodniki pokazują
instalację i pierwsze użycie.

| Rodzina | Co udostępnia | Przewodnik |
| --- | --- | --- |
| Common | `UniqueIndex` do budowy niemutowalnej mapy i odrzucania zduplikowanych kluczy. | [Common](../../../docs/libraries/common.md) |
| Cache | `CacheStore`; pamięć lokalna bez profilu `redis`, Redis-backed store z profilem `redis`; typed get, TTL i compare-and-replace. | [Cache](../../../docs/libraries/cache.md) |
| Pub/Sub | Kontrakty publikacji i odbioru wiadomości oraz adapter Redis broadcast. | [Pub/Sub](../../../docs/libraries/pubsub.md) |
| Idempotency | Ochrona endpointu komend przed retry duplikującym tę samą operację; może korzystać z `CacheStore`. | [Idempotency](../../../docs/libraries/idempotency.md) |
| Data | Ogólne wzorce JPA, QueryDSL, Spring Data i Blaze Entity Views. | [Data](../../../docs/libraries/data.md) |
| Search | Abstrakcje i usługi Elasticsearch; predicates dla exact, text, range, nested oraz kompozycji boolean. | [Search](../../../docs/libraries/search.md) |
| Event | Typowane zdarzenia lokalne lub Kafka, routing i listenery po commit albo rollback transakcji. | [Event](../../../docs/libraries/event.md) |
| Stream | Subskrypcje SSE i powiadomienia o odświeżeniu zasobu, rozsyłane między podami przez Redis Pub/Sub. | [Stream](../../../docs/libraries/stream.md) |
| Security | `SecurityContext`, integracja Spring Security/Keycloak oraz endpointy auth. | [Security](../../../docs/libraries/security.md) |
| Eureka | Rejestracja i odkrywanie usług przez Spring Cloud Netflix Eureka. | [Eureka](../../../docs/libraries/eureka.md) |
| Fault Tolerance | Domyślna integracja CircuitBreaker/Resilience4j dla downstream calls i OpenFeign. | [Fault Tolerance](../../../docs/libraries/fault-tolerance.md) |
| Logger | Neutralne kontrakty logowania oraz domyślna implementacja przez Spring Commons Logging. | [Logger](../../../docs/libraries/logger.md) |

## Wybór modułu

`common` służy do współdzielenia neutralnych kontraktów, a `api` udostępnia
kontrakty i punkty rozszerzeń bez implementacji. Aplikacja wybiera moduł `core`,
który implementuje i eksportuje warstwy tej samej biblioteki. Nie dodawaj
`core` innej biblioteki jako skrótu do jej konfiguracji. Zawsze potwierdź
dokładną zależność w przewodniku danej rodziny.

## Źródła

- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Indeks dokumentacji](../../../docs/index.md)
- [Katalog modułów](module-catalog.md)
- [Granice modułów](module-boundaries.md)
