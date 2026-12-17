# Zgłaszanie odświeżenia

Załóżmy, że klient obserwuje zamówienie `42` przez `GET /streams/orders/42`. Po zmianie zamówienia aplikacja zgłasza jego nową wersję. Stream dostarcza klientowi sygnał SSE, a klient pobiera zamówienie z API.

## 1. Skonfiguruj Stream

Dodaj zależności i importy z [przewodnika Stream](../stream.md). Włącz profile `stream,redis` i ustaw połączenie z Redis.

~~~yaml
spring:
  application:
    name: orders
  profiles:
    active: stream,redis
ravcube:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
~~~

Stream sam importuje Pub/Sub. Przy zwykłym zgłaszaniu zmian nie dodajesz osobnej konfiguracji publishera ani listenera Redis.

## 2. `RefreshNotifier.publish(...)` w serwisie

Wstrzyknij `RefreshNotifier` do serwisu zapisującego dane. Przykład zakłada, że aplikacja ma encję `Order` z identyfikatorem tekstowym, wersją i metodą `changeStatus`, a `OrderRepository` udostępnia operacje Spring Data JPA.

~~~java
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshMessage;
import com.ravcube.jcube.lib.stream.common.pubsub.RefreshNotifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OrderService {
    private final OrderRepository orders;
    private final RefreshNotifier refreshNotifier;

    OrderService(OrderRepository orders, RefreshNotifier refreshNotifier) {
        this.orders = orders;
        this.refreshNotifier = refreshNotifier;
    }

    @Transactional
    public void changeStatus(String id, String status) {
        var order = orders.findById(id).orElseThrow();
        order.changeStatus(status);
        orders.saveAndFlush(order);
        refreshNotifier.publish(new RefreshMessage("orders", order.getId(), order.getVersion()));
    }
}
~~~

`orders` w wiadomości musi odpowiadać nazwie zasobu w adresie SSE. Identyfikator musi odpowiadać ID subskrybowanemu przez klienta. Wersja powinna być nieujemna i odpowiadać zapisanej wersji zasobu.

`RefreshNotifier.publish(...)` to metoda instancji. Wywołuj ją przez wstrzyknięte pole `refreshNotifier` wewnątrz aktywnej transakcji Spring. Wywołanie metody serwisu musi przejść przez bean Spring, aby zadziałało `@Transactional`.

## 3. Co dzieje się po wywołaniu

1. `RefreshNotifier` rejestruje publikację po zatwierdzeniu transakcji.
2. Po commit adapter serializuje sygnał do JSON i wysyła go przez `PubSubPublisher` do kanału `ravcube:stream:refresh:orders`.
3. Redis przekazuje wiadomość wszystkim aktywnym instancjom usługi. Każda instancja Stream odbiera ją przez Pub/Sub.
4. Każda instancja wysyła zdarzenie SSE `refresh` do swoich klientów subskrybujących `orders/42`.
5. Klient pobiera aktualny stan, na przykład przez `GET /orders/42`.

Wiadomość Redis zawiera nazwę zasobu, ID i wersję.

~~~json
{"resourceName":"orders","resourceId":"42","version":7}
~~~

Zdarzenie SSE dla klienta zawiera ID i wersję.

~~~text
event: refresh
data: {"resourceId":"42","version":7}
~~~

Przykład obsługi w przeglądarce znajdziesz w [subskrypcji SSE](sse.md).

## 4. Commit, rollback i ponowne połączenie

Po rollback sygnał nie jest wysyłany. Wywołanie poza aktywną transakcją zgłasza `IllegalStateException`.

Publikacja po commit działa w trybie best effort. Awaria procesu lub Redis może spowodować utratę sygnału. Redis Pub/Sub nie odtwarza wiadomości dla rozłączonych klientów. Po ponownym połączeniu klient powinien pobrać aktualny stan z API.

Stream służy do odświeżania widoku. Dla trwałych zdarzeń biznesowych zobacz [Event i Outbox](../event.md).
