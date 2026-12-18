---
type: concept
title: "Strategia testowania i test-support"
updated: "2026-12-18"
source_count: 3
tags: [testing, Testcontainers]
---

# Strategia testowania i test-support

## Wersje kontenerów

[Główna konfiguracja Gradle](../../../build.gradle.kts) wymusza BOM
Testcontainers w wersji z [katalogu](../../../gradle/libs.versions.toml).
Zapobiega to mieszaniu modułów Testcontainers 2 z rdzeniem 1.x zarządzanym
przez Spring Boot. Testy integracyjne wymagają dostępnego Dockera lub Podmana.
W GitHub Actions krok `docker info` sprawdza dostępność demona przed testami.

Testy są wykonywalnym kontraktem zachowania. Testują obserwowalne wyniki przez
publiczne granice i opisują scenariusz językiem domeny. Nie testują prywatnych
pól, metod, kolekcji ani przypadkowej liczby wywołań współpracowników.

## Dobierz test do granicy

- **Domena/aplikacja** — rzeczywiste obiekty i nazwane, deterministyczne fakes
  na stabilnych portach; bez Springa i transportu, gdy nie są przedmiotem testu.
- **HTTP/API** — rzeczywiste beany Spring i publiczny punkt wejścia. Dla granicy
  API używaj pełnego `@SpringBootTest` i RestAssured wobec uruchomionego
  serwera, zamiast `@WebMvcTest` z mockami serwisów. SSE pozostaje przy
  `HttpClient`, który obsługuje otwarte strumienie odpowiedzi.
- **Adapter zewnętrzny** — moduł `test:*` i Testcontainers, gdy zachowanie
  usługi ma znaczenie: serializacja, połączenie, transakcja, retry lub routing.
- **Stream** — `stream:core` pokrywa routing, limity i współbieżność rejestru;
  `stream:api` sprawdza realny przepływ HTTP → `RefreshNotifier` → commit
  transakcji → Redis Pub/Sub → listener → SSE, także między dwiema instancjami.

Mocki nie są domyślną metodą w testach API, HTTP, SSE, event, messaging,
persistence i cache. Nie używaj losowego `Thread.sleep`; dla zachowań
asynchronicznych dostępny jest `test:awaitility`.

## Równoległość

[Gradle](../../../build.gradle.kts) uruchamia klasy JUnit równolegle, z limitem
dwóch wątków na proces testowy. Metody jednej klasy domyślnie wykonują się
kolejno. Testy HTTP używają portów losowanych przez serwer. Dane powinny mieć
unikalne identyfikatory. Klasy czyszczące wspólną bazę, indeks lub stan zdarzeń
chronią ten zasób przez `@ResourceLock`. Nowe testy muszą zachować tę zasadę.
Blokady JUnit działają w obrębie jednego procesu testowego. Przy współdzieleniu
usługi między procesami izoluj również nazwy baz, indeksów i topiców.

## Wspólne moduły

`test:common` udostępnia infrastrukturę współdzielonych kontenerów.
`test:awaitility` udostępnia `Eventually` do czekania na sukces, asercję,
warunek lub wyjątek. Pozostałe moduły `test:*` startują odpowiednią prawdziwą
usługę i wstrzykują konfigurację do testu.

| Zależność | Użyj, gdy test obejmuje |
| --- | --- |
| `test:redis` | TTL, serializację Redis, atomowe operacje, cache/idempotencję lub Stream Pub/Sub. |
| `test:kafka` | publikację, odbiór, nazwy topiców, nagłówki albo serializację. |
| `test:postgresql` | mapowania, migracje, zapytania SQL lub transakcje. |
| `test:elasticsearch` | indeksy, mapowania, nested queries lub realne wyszukiwanie. |
| `test:keycloak` | prawdziwe tokeny, odpowiedzi dostawcy i integrację filtrów. |
| `test:eureka` | rejestrację, discovery i integrację Feign/LoadBalancer. |

Aktywuj profil produkcyjny wraz ze stałą profilu testowego modułu. Nie kopiuj
konfiguracji kontenera do każdego testu. Nie uruchamiaj kontenera, jeśli
zachowanie da się udowodnić bez zewnętrznej usługi.

## Profile PostgreSQL i Kafka

Przy wspólnym teście PostgreSQL i Kafka aktywuj profile `postgresql`, `kafka`
oraz stałe obu profili testowych. Profile udostępniają wspólną sieć kontenerów.
W [testach outboxa](event-outbox.md) aplikacja testowa uruchamia Connect,
a moduł outbox sam rejestruje connector.

## Źródła

- [Zasady rozwoju repozytorium](repository-engineering-rules.md)
- [Mapa projektu](../../../docs/getting-started/project-map.md)
- [Test Modules](../../../docs/test-modules/index.md)
- [Test common](../../../docs/test-modules/common.md)
- [Awaitility](../../../docs/test-modules/awaitility.md)
- [Stream](../../../docs/libraries/stream.md)
- [Integracja HTTP Idempotency](../../../lib/idempotency/core/src/test/java/com/ravcube/jcube/lib/idempotency/IdempotencyWebIntegrationTest.java)
- [Integracja HTTP Security](../../../lib/security/core/src/test/java/com/ravcube/jcube/lib/security/test/SecurityApiContainerIntegrationTest.java)
