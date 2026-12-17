# Stream

Wysyła sygnały odświeżenia zasobów przez SSE. Redis Pub/Sub przekazuje sygnał między instancjami aplikacji.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.stream:api")
    implementation("com.ravcube.jcube.lib.logger:api")
}
~~~

Wersje ustala [BOM JCube](../getting-started/index.md).

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.stream</groupId>
  <artifactId>api</artifactId>
</dependency>
<dependency>
  <groupId>com.ravcube.jcube.lib.logger</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.stream.config.StreamApiConfiguration;
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({StreamApiConfiguration.class, LoggerConfiguration.class})
class StreamConfiguration {}
~~~

Włącz profile `stream` i `redis`. Nazwę aplikacji i połączenie Redis ustaw zgodnie z [przykładem konfiguracji](stream/refresh.md).

## Jak Stream współpracuje z Pub/Sub

Stream importuje konfigurację Pub/Sub automatycznie. W aplikacji wstrzykujesz `RefreshNotifier` i przekazujesz mu nazwę zasobu, identyfikator oraz wersję. Stream wysyła sygnał przez Redis po zatwierdzeniu transakcji.

Każda instancja usługi odbiera sygnał z tego samego kanału Redis. Następnie przekazuje zdarzenie SSE `refresh` do swoich klientów, którzy subskrybują dany zasób. Klient pobiera aktualne dane z API.

```mermaid
sequenceDiagram
    participant App as Serwis aplikacji
    participant Redis as Redis Pub/Sub
    participant A as Stream instancji A
    participant B as Stream instancji B
    participant Client as Klient SSE
    participant API as API zamówień
    App->>App: Zapis i RefreshNotifier.publish
    Note over App: Publikacja po commit
    App->>Redis: Sygnał odświeżenia
    Redis-->>A: Sygnał
    Redis-->>B: Sygnał
    B-->>Client: SSE refresh dla subskrybowanego zasobu
    Client->>API: GET aktualnych danych
```

Wszystkie instancje tej samej usługi muszą używać tego samego Redis i nazwy aplikacji. Szczegóły kanału i pełny przykład znajdziesz w [zgłaszaniu odświeżenia](stream/refresh.md).

## `RefreshNotifier.publish(...)` — zgłoszenie odświeżenia

Metoda `RefreshNotifier.publish(RefreshMessage)` zgłasza zmianę zasobu. Wstrzyknij `RefreshNotifier` do serwisu i wywołaj metodę na tej instancji w aktywnej transakcji.

~~~java
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshMessage;
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshNotifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OrderUpdates {
    private final RefreshNotifier refreshNotifier;

    OrderUpdates(RefreshNotifier refreshNotifier) {
        this.refreshNotifier = refreshNotifier;
    }

    @Transactional
    public void update(String id, long version) {
        // Zapis zmiany
        refreshNotifier.publish(new RefreshMessage("orders", id, version));
    }
}
~~~

Sygnał jest publikowany po commit. Klient pobiera aktualny stan z API.

## Więcej

- [Zgłaszanie odświeżenia od zapisu do SSE](stream/refresh.md)
- [Subskrypcja SSE](stream/sse.md)
- [Profile i limity](stream/configuration.md)
- [Pub/Sub między instancjami](pubsub.md)

## Testy integracyjne

- [Redis w testach](../test-modules/redis.md)
