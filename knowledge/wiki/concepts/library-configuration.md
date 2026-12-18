---
type: concept
title: "Konfiguracja i zachowanie bibliotek"
updated: "2026-12-16"
tags: [libraries, configuration]
---

# Konfiguracja i zachowanie bibliotek

Publiczne przewodniki pokazują instalację i pierwsze użycie. Poniżej opisano
szczegóły potrzebne przy analizie działania i zmianach bibliotek. Wartości
domyślne można sprawdzić w plikach `application-*.yml` i konfiguracjach Spring
w katalogach źródłowych.

## Cache i Pub/Sub

[Cache](../../../lib/cache) udostępnia `CacheStore` z operacjami get, put,
putIfAbsent, replace i delete. Bez profilu `redis` używa pamięci procesu.
Redis serializuje wartości przez mechanizm JDK, a replace sprawdza poprzednią
wartość w transakcji Redis. Odrzucona transakcja `WATCH`/`EXEC` zwraca `false`,
więc wywołujący może ponowić zmianę po odczytaniu aktualnej wartości. TTL jest
przekazywany jako `Duration`.
[Test kolizji](../../../lib/cache/core/src/test/java/com/ravcube/jcube/lib/cache/RedisCacheStoreTest.java)
sprawdza zmianę klucza podczas transakcji.
Konfiguracja połączenia korzysta z `spring.data.redis.*` i ustawień
`ravcube.redis.*`.

[Pub/Sub](../../../lib/pubsub) przekazuje tekst aktywnym subskrybentom.
`PubSubMessageHandler.channel()` wskazuje kanał, a `onMessage` odbiera tekst.
Redis nie przechowuje wiadomości dla rozłączonych odbiorców.

## Idempotency

[Idempotency](../../../lib/idempotency) wybiera magazyn oparty na `CacheStore`,
gdy bean jest dostępny. W przeciwnym razie używa magazynu w pamięci.
`ravcube.idempotency.key-prefix` zmienia prefiks kluczy. Powtórzenie z inną
treścią jest odrzucane na podstawie odcisku żądania. Dla wielu instancji
potrzebny jest współdzielony magazyn.

## Data i Search

[Data](../../../lib/data) łączy Spring Data JPA, QueryDSL i Blaze Entity Views.
`BlazeConfig` skanuje pakiety z `ravcube.data.base-packages`.
`GenericService` udostępnia wyszukiwanie, stronicowanie, zapis i usuwanie.
Widoki można przekazać jako klasę wyniku do `findAll`.

[Search](../../../lib/search) udostępnia `SearchService`, repozytoria i DSL
`SearchQuery`. Profil `elasticsearch` włącza konfigurację repozytoriów.
Ustaw `ravcube.search.uris`, dane dostępu oraz opcjonalnie
`ravcube.search.connection-timeout`, `ravcube.search.socket-timeout` i
`ravcube.search.base-packages`. Predykaty obsługują m.in. term, match, zakresy
oraz zagnieżdżone pola.

## Security i Eureka

[Security](../../../lib/security) w profilu `keycloak` ustawia filtr JWT,
który kopiuje role i atrybuty do `SecurityContext` na czas żądania.
Adres realm i klienta ustawiają `ravcube.keycloak.issuer-uri` i
`ravcube.keycloak.client-id`. Ścieżkę operacji logowania zmienia
`ravcube.security.auth.path`.

[Eureka](../../../lib/eureka) mapuje `ravcube.eureka.default-zones`,
`ravcube.eureka.app-name` oraz ustawienia odświeżania rejestru i dzierżawy
na konfigurację klienta Spring Cloud. Profil `eureka` aktywuje ustawienia.

## Odporność i logowanie

[Odporność](../../../lib/fault-tolerance) ustawia wartości domyślne
Resilience4j i integrację OpenFeign. Profil `fault-tolerance` udostępnia progi
pod `ravcube.fault-tolerance.circuitbreaker.*`, m.in. rozmiar okna,
minimalną liczbę wywołań, próg błędów i czas otwarcia.

[Logger](../../../lib/logger) udostępnia `LoggerFactory` i `Logger` w
`common`. `LoggerConfiguration` rejestruje adapter Spring Commons Logging.
Moduły korzystające z kontraktu nie muszą wybierać adaptera.

Przepływ transakcji, ustawienia Kafka Connect, odzyskiwanie prób i ograniczenia
opisują [Event](event-reference.md) i [Outbox](event-outbox.md).
Powiadomienia SSE, limity i kanały Redis opisują [Stream](stream-reference.md)
oraz [granica Stream/Event](stream-event-boundary.md).

Konfigurację kontenerów opisuje [katalog testowy](test-module-reference.md).
