# Project Map

Use this page to find the module that provides the capability you need.

## Production modules

| Module | Owns | Use when |
| --- | --- | --- |
| `lib:common` | Small reusable utilities. | A helper is useful across unrelated modules. |
| `lib:cache:common` | Neutral `CacheStore` contract. | A reusable library needs cache behavior without an implementation. |
| `lib:cache:api` | Cache contracts without an implementation. | A module needs the API artifact only. |
| `lib:cache:core` | In-memory and Redis implementations; exports API and common. | An app needs concrete cache storage. |
| `lib:pubsub:common` | Neutral Pub/Sub publisher and handler contracts. | A module needs publish/subscribe ports without Redis details. |
| `lib:pubsub:api` | Pub/Sub facade with Redis implementation. | An app needs Redis broadcast messaging. |
| `lib:pubsub:core` | Spring Data Redis publisher and listener container. | A service provides the Redis transport implementation. |
| `lib:idempotency:core` | HTTP idempotency for Spring MVC. | A command endpoint must be safe to retry. |
| `lib:data` | Generic JPA/QueryDSL/Entity View support. | A JPA service follows common repository patterns. |
| `lib:search:api` | Public Elasticsearch query and repository contracts. | Application code needs the search API. |
| `lib:search:core` | Elasticsearch implementation and Spring configuration; exports API. | An app needs full-text or indexed document search. |
| `lib:event:common` | Transport-neutral event contracts. | A module defines events or implements `EventPublisher` without depending on Spring. |
| `lib:event:api` | Event facade and public `Default...Publisher` / `Default...Listener` classes. | An app publishes typed events or registers outbox publishers. |
| `lib:event:core` | Routing, adapters and abstract publisher bases used by the API classes. | The API facade provides its runtime implementation. |
| `lib:outbox:common` | Neutral outbox writer contract. | A module defines or consumes the outbox port. |
| `lib:outbox:api` | PostgreSQL outbox configuration facade. | An app enables the outbox runtime. |
| `lib:outbox:core` | JPA entities, repositories and rollback recovery for Debezium CDC; uses `lib:data`. | The API facade provides its runtime implementation. |
| `lib:stream:common` | Transport-neutral refresh contract. | A module defines a refresh without depending on SSE or Kafka. |
| `lib:stream:api` | Stream facade with its implementation. | An app exposes server-sent events. |
| `lib:stream:core` | SSE, HTTP and refresh handling through Pub/Sub. | A Spring service exposes server-sent events. |
| `lib:security:api` | Keycloak client contract. | Code needs the Keycloak auth client API. |
| `lib:security:core` | Security context and Spring Security integration; exports API. | A service authenticates through Keycloak. |
| `lib:eureka:api` | Eureka-facing contracts and client APIs. | Code needs discovery-related API. |
| `lib:eureka:core` | Eureka integration; exports API. | A service participates in discovery. |
| `lib:fault-tolerance:core` | Circuit breaker defaults. | A service calls another service and needs failure isolation. |
| `lib:logger:common` | Neutral `Logger` and `LoggerFactory` contracts. | A reusable library needs logging without selecting a backend. |
| `lib:logger:api` | Logging contracts without an implementation. | A module needs only the API artifact. |
| `lib:logger:core` | Spring Commons Logging adapter; exports API/common. | An app needs the default logger implementation. |

Cache, Pub/Sub, Event, Stream, and Logger use a three-module layout: `common`
owns neutral contracts, `api` exports common and composes its own `core` with an
implementation dependency, and `core` implements the contracts. The direction
is `api -> core`, `api -> common`, and `core -> common`. Consumers use the
relevant `api` facade. Single-module
libraries such as `lib:common`, `lib:data`, `lib:idempotency:core`, and
`lib:fault-tolerance:core` own their focused capability without empty layers.
Security and Eureka remain two-module families because they have no separate
neutral contract module.

## Test modules

| Module | Use when |
| --- | --- |
| `test:common` | Building reusable Testcontainers modules. |
| `test:awaitility` | Waiting for asynchronous behavior in tests. |
| `test:redis` | Testing real Redis behavior. |
| `test:kafka` | Testing real Kafka publishing or listening. |
| `test:postgresql` | Testing real database mappings or queries. |
| `test:elasticsearch` | Testing real Elasticsearch indexing or queries. |
| `test:keycloak` | Testing real Keycloak integration. |
| `test:eureka` | Testing real service registration or discovery. |

Test modules provide reusable infrastructure for behavior tests. Prefer these
modules over duplicated container setup in production library tests.
