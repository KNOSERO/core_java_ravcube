---
type: concept
title: "Szczegóły biblioteki Stream"
updated: "2026-12-16"
tags: [stream, reference]
---

# Stream

## Wyjaśnienie

Stream jest biblioteką do informowania klienta, że wskazany zasób został zmieniony.
Nie przesyła obiektu biznesowego. Zdarzenie SSE zawiera tylko:

~~~json
{"resourceId":"123","version":42}
~~~

Po otrzymaniu powiadomienia klient odczytuje aktualny stan przez zwykły endpoint
REST. Dzięki temu autoryzacja pozostaje przy endpointcie właściciela zasobu, a
Stream nie przenosi danych biznesowych przez wspólny kanał.

Subskrypcja pojedynczego i wielu elementów używa tego samego modelu. Aktualizacja
jednego ID trafia wyłącznie do subskrypcji, które zawierają to ID.

## Instalacja

~~~kotlin
dependencies {
    implementation(project(":lib:stream:api"))
    implementation(project(":lib:logger:api"))
}
~~~

Aplikacja dodaje fasadę `stream:api`, która dołącza implementację Stream i
`pubsub:api`. Refresh między instancjami wykorzystuje osobną bibliotekę Pub/Sub
z adapterem Redis i wymaga profili `stream` oraz `redis`. Stream nie korzysta z
Event/Kafka do refreshy SSE.

W konfiguracji aplikacji zaimportuj jawnie konfiguracje Stream i Logger:

~~~java
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import com.ravcube.jcube.lib.stream.config.StreamApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({
        StreamApiConfiguration.class,
        LoggerConfiguration.class
})
class StreamConfiguration {
}
~~~

`StreamApiConfiguration` rejestruje adaptery Stream. `LoggerConfiguration`
udostępnia backend logowania z `logger:core`.

## Pierwsze użycie

Klient otwiera subskrypcję:

~~~http
GET /streams/claims?ids=123&ids=456
Accept: text/event-stream
~~~

Następnie aplikacja publikuje po udanej zmianie zasobu:

~~~java
refreshNotifier.publish(
        new RefreshMessage("claims", claimId, claimVersion)
);
~~~

`refreshNotifier` to wstrzyknięty `RefreshNotifier` z
`stream:common`.

Publikacja musi być wykonana wewnątrz aktywnej transakcji. Po AFTER_COMMIT
Stream publikuje refresh do Redis dopiero po commicie. Każdy pod subskrybuje
wspólny kanał, a klient ponownie pobiera stan:

~~~http
GET /claims/123
~~~

Przykład klienta:

~~~javascript
const stream = new EventSource("/streams/claims?ids=123&ids=456");

stream.addEventListener("refresh", async event => {
    const notification = JSON.parse(event.data);
    const response = await fetch("/claims/" + notification.resourceId);

    if (response.status === 404) {
        removeClaim(notification.resourceId);
        return;
    }

    renderClaim(await response.json());
});
~~~

## Główny przepływ

~~~mermaid
sequenceDiagram
    participant Client as Klient
    participant REST as REST właściciela zasobu
    participant PodA as Pod serwisu
    participant Redis as Kanał Pub/Sub serwisu

    Client->>REST: GET /claims/123
    REST-->>Client: stan początkowy
    Client->>PodA: GET /streams/claims?ids=123
    PodA-->>Client: połączenie SSE
    PodA->>Redis: refresh po AFTER_COMMIT
    Redis-->>PodA: broadcast do subskrybentów
    Redis-->>PodB: broadcast do subskrybentów
    PodA-->>Client: resourceId + version
    Client->>REST: GET /claims/123
    REST-->>Client: aktualny stan
~~~

## Wiele podów i izolacja serwisów

Dla `spring.application.name=claims-service`:

~~~text
channel:        ravcube:stream:refresh:claims-service
~~~

~~~mermaid
graph LR
    Refresh[Refresh claims] --> Channel[Redis Pub/Sub claims-service]
    Channel --> RegistryA[SSE registry poda A]
    Channel --> RegistryB[SSE registry poda B]
    RegistryA --> ClientA[Klient A]
    RegistryB --> ClientB[Klient B]
~~~

Każdy pod tego samego serwisu subskrybuje ten sam kanał Redis, więc każdy
otrzymuje refresh i aktualizuje własne połączenia SSE. Inny serwis ma osobny
kanał. Redis Pub/Sub nie buforuje wiadomości dla niedostępnego poda; klient po
reconnect pobiera aktualny stan przez REST.

## Konfiguracja

Domyślna konfiguracja:

~~~yaml
ravcube:
  stream:
    path: /streams
    timeout: PT30M
    max-ids-per-subscription: 100
    max-subscriptions: 1000
~~~

Wartości można nadpisać. Limity są lokalne dla jednej instancji aplikacji:

~~~yaml
ravcube:
  stream:
    path: /custom-streams
    timeout: PT10M
    max-ids-per-subscription: 50
    max-subscriptions: 500
~~~

Aktywuj profile `stream` i `redis`. `spring.application.name` wyznacza kanał;
można podać osobną nazwę w `ravcube.stream.pubsub.service-name`. Połączenie Redis
konfiguruje osobna biblioteka Pub/Sub przez `spring.data.redis.*`; ustawienia
można przekazać przez `ravcube.redis.host`, `ravcube.redis.port`,
`ravcube.redis.database`, `ravcube.redis.username`, `ravcube.redis.password` i
`ravcube.redis.timeout`.

Znaczenie limitów:

- max-ids-per-subscription ogranicza liczbę ID w jednym połączeniu.
- max-subscriptions ogranicza liczbę połączeń w jednej JVM.

## Zachowanie SSE

- Stream nie wysyła initial snapshotu.
- Po reconnect klient powinien ponownie pobrać stan przez REST.
- Wiadomość jest tylko sygnałem do odczytu aktualnego stanu, nie historią zmian.

Błędy subskrypcji:

| Sytuacja | HTTP |
| --- | --- |
| brak ID, puste ID lub niepoprawne parametry | 400 Bad Request |
| przekroczenie limitu ID lub aktywnych połączeń | 429 Too Many Requests |

## Redis Pub/Sub

Refresh jest publikowany przez `RefreshNotifier` po `AFTER_COMMIT`.
Każda instancja nasłuchuje kanału `ravcube:stream:refresh:<service-name>`.
Domyślną nazwą usługi jest `spring.application.name`; można ją nadpisać przez
`ravcube.stream.pubsub.service-name`. Połączenie Redis jest konfigurowane przez
moduł Pub/Sub. Błąd publikacji jest logowany, a wiadomość nie jest ponawiana.

Pub/Sub dostarcza wiadomości tylko aktywnym subskrybentom. Refresh jest
powiadomieniem best-effort, nie trwałym zapisem ani uporządkowaną historią;
klient odczytuje aktualny stan z REST.

## Testowanie

Testy stream:core działają bez HTTP i Redis. Sprawdzają routing po ID, limity
subskrypcji i sprzątanie zamkniętych połączeń.

Testy stream:api używają pełnego Spring context, realnego klienta HTTP,
realnej granicy transakcji i Redis Testcontainer. Sprawdzają:

~~~text
HTTP subscription
    -> RefreshNotifier
    -> AFTER_COMMIT
    -> Redis Pub/Sub Testcontainer
    -> lokalny registry SSE
    -> HTTP SSE client
~~~

Weryfikowane są także routing do właściwej subskrypcji oraz brak refreshu po
rollbacku. Testy nie zastępują tych granic mockami.

Testowa aplikacja importuje jawnie konfigurację Stream i Logger.

## Kod źródłowy

- [Kontrakty Stream](../../../lib/stream/common)
- [Konfiguracja publiczna](../../../lib/stream/api)
- [Implementacja SSE i Redis](../../../lib/stream/core)
