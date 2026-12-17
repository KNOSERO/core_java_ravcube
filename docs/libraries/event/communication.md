# Komunikacja zdarzeń

Przykład dotyczy zamówień. Po zapisaniu zamówienia aplikacja może uruchomić lokalną obsługę po commit lub przekazać zdarzenie przez Outbox do innej usługi. W obu przypadkach serwis wywołuje `EventPublisher.publish(...)`.

~~~mermaid
flowchart TD
    A["Serwis w transakcji"] --> B["EventPublisher.publish"]
    B --> C["Publisher dla typu zdarzenia"]
    C --> D["Lokalny commit lub rollback"]
    D --> E["Listener w aplikacji"]
    C --> F["Outbox w PostgreSQL"]
    F --> G["Debezium"]
    G --> H["Kafka"]
    H --> I["Listener innej usługi"]
~~~

## 1. Zdarzenie i wywołanie

Zainstaluj Event i zaimportuj konfigurację z [głównego przewodnika](../event.md). Zdefiniuj zdarzenie `OrderCreated` tak jak w tym przewodniku. W serwisie wstrzyknij `EventPublisher`.

~~~java
import com.ravcube.jcube.lib.event.api.EventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OrderService {
    private final OrderRepository orders;
    private final EventPublisher events;

    OrderService(OrderRepository orders, EventPublisher events) {
        this.orders = orders;
        this.events = events;
    }

    @Transactional
    public void create(Order order) {
        var saved = orders.save(order);
        events.publish(new OrderCreated(saved.getId()));
    }
}
~~~

`OrderRepository` i `Order` są klasami aplikacji. Przykład zakłada tekstowy identyfikator zamówienia. Wywołaj serwis przez bean Spring, aby działało `@Transactional`.

Router wybiera publisher według rzeczywistej klasy zdarzenia. Gdy nie ma publishera dla tego typu, pomija zdarzenie. Dla jednego typu zarejestruj jeden publisher. Możesz zarejestrować wiele listenerów dla tego samego źródła i typu.

Możesz też wywołać `events.publish(List.of(eventA, eventB))`. Router obsługuje każde zdarzenie osobno, zgodnie z zarejestrowanym publisherem jego typu.

## 2. Obsługa lokalna po commit

Zarejestruj publisher i listener jako beany Spring.

~~~java
import com.ravcube.jcube.lib.event.publisher.DefaultCommitPublisher;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedPublisher extends DefaultCommitPublisher<OrderCreated> {}
~~~

~~~java
import com.ravcube.jcube.lib.event.listener.DefaultCommitListener;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedListener extends DefaultCommitListener<OrderCreated> {
    @Override
    public void on(OrderCreated event) {
        // Obsłuż zatwierdzone zamówienie.
    }
}
~~~

~~~mermaid
sequenceDiagram
    participant S as OrderService
    participant E as EventPublisher
    participant T as Spring
    participant L as Listener
    S->>E: publish(OrderCreated)
    E->>T: Rejestracja zdarzenia
    S->>T: Commit transakcji
    T->>L: on(OrderCreated)
~~~

Po rollback listener commit się nie uruchomi. Dla obsługi wycofania użyj osobnego typu zdarzenia oraz `DefaultRollbackPublisher` i `DefaultRollbackListener`. Zarejestruj zdarzenie w aktywnej transakcji. Domyślna obsługa lokalna nie uruchamia się poza transakcją. Zdarzenie lokalne nie jest trwale zapisane. Jeśli listener zapisuje dane po zakończeniu transakcji, rozpocznij osobną transakcję dla tego zapisu.

## 3. Komunikacja między usługami przez Kafka

Skonfiguruj [Outbox i Debezium](../outbox.md) oraz [połączenie Kafka](kafka.md). W usłudze wysyłającej zastąp lokalny `OrderCreatedPublisher` publisherem Outbox. Serwis nadal wywołuje `events.publish(...)`.

~~~java
import com.ravcube.jcube.lib.event.outbox.DefaultKafkaOutboxCommitPublisher;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedOutboxPublisher
        extends DefaultKafkaOutboxCommitPublisher<OrderCreated> {}
~~~

~~~mermaid
sequenceDiagram
    participant S as OrderService
    participant P as Outbox publisher
    participant DB as PostgreSQL
    participant D as Debezium
    participant K as Kafka
    participant L as Usługa odbierająca
    S->>P: publish(OrderCreated)
    P->>DB: Zapis zdarzenia w transakcji zamówienia
    S->>DB: Commit
    DB-->>D: Zatwierdzony wpis
    D->>K: orders.created.commit
    K->>L: Odczyt wiadomości
~~~

Przy rollback zapis zamówienia i wpis commit w Outbox zostają wycofane. Po commit Debezium odczytuje wpis i przekazuje go do Kafka. Adres tematu pochodzi z `@Topic("orders.created")` z przykładu `OrderCreated`. `getKey()` określa klucz wiadomości Kafka. W przykładzie jest nim identyfikator zamówienia.

W usłudze odbierającej aktywuj profil `kafka`, ustaw połączenie według [Kafka](kafka.md) i zaimportuj konfigurację listenerów.

~~~java
import com.ravcube.jcube.lib.event.config.ConfigKafkaEventListeners;
import com.ravcube.jcube.lib.event.publisher.ConfigRoutingEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({ConfigRoutingEventPublisher.class, ConfigKafkaEventListeners.class})
class KafkaEventsConfiguration {}
~~~

~~~java
import com.ravcube.jcube.lib.event.listener.DefaultKafkaCommitListener;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedKafkaListener extends DefaultKafkaCommitListener<OrderCreated> {
    @Override
    public void on(OrderCreated event) {
        // Zaktualizuj dane usługi odbierającej.
    }
}
~~~

Odbiorca potrzebuje zgodnego typu zdarzenia i własnej grupy konsumentów. Instancje tej samej usługi zwykle używają tej samej grupy. Obsługa powinna tolerować ponowne dostarczenie wiadomości, na przykład przez zapis identyfikatora przetworzonego zdarzenia.

## 4. Powiadomienie o rollback przez Kafka

Jeśli potrzebujesz osobnego zdarzenia o wycofaniu, zarejestruj jego typ i publisher. Wywołaj `events.publish(new OrderRejected(id))` w transakcji przed jej wycofaniem. Wyjątek musi powodować rollback zgodnie z regułami Spring.

~~~java
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.annotation.Topic;

@Topic("orders.rejected")
public record OrderRejected(String id) implements DomainEvent {}
~~~

~~~java
import com.ravcube.jcube.lib.event.outbox.DefaultKafkaOutboxRollbackPublisher;
import org.springframework.stereotype.Component;

@Component
class OrderRejectedOutboxPublisher
        extends DefaultKafkaOutboxRollbackPublisher<OrderRejected> {}
~~~

Na przykład w metodzie serwisu z `@Transactional` możesz zarejestrować powiadomienie przed operacją, która może się nie powieść.

~~~java
events.publish(new OrderRejected(id));
// Dalsza operacja może wywołać rollback transakcji.
~~~

Publisher rejestruje próbę w Outbox. Po rollback zapisuje zdarzenie w osobnej transakcji. Po commit zdarzenie rollback nie jest wysyłane. Gdy proces zakończy się w trakcie transakcji, mechanizm odzyskiwania sprawdza niedokończone próby po skonfigurowanym czasie. Szczegóły ustawień opisuje [konfiguracja Outbox](../outbox/configuration.md).

Odbiorca używa `DefaultKafkaRollbackListener<OrderRejected>`. Temat dla tego przykładu to `orders.rejected.rollback`. Także tutaj uwzględnij możliwość ponownego dostarczenia.

## Dalej

- [Commit i rollback w aplikacji](transactions.md)
- [Konfiguracja Kafka](kafka.md)
- [Outbox i Debezium](../outbox.md)

