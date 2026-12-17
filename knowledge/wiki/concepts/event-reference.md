---
type: concept
title: "Szczegóły biblioteki Event"
updated: "2026-12-17"
tags: [event, reference]
---

# Event

Biblioteka Event przekazuje typowane zdarzenia domenowe po zakończeniu transakcji.
Służy do uruchamiania reakcji lokalnie albo przez Kafka, bez wiązania kodu
domenowego z mechanizmem transportowym. Nie jest magazynem zdarzeń ani
mechanizmem odtwarzania historii.

Przepływ z perspektywy klienta pokazuje [przewodnik komunikacji](../../../docs/libraries/event/communication.md). Routing wybiera publisher według dokładnej klasy zdarzenia i pomija typ bez publishera.

## Moduły i granice

| Moduł | Odpowiedzialność | Zależności techniczne |
| --- | --- | --- |
| lib:event:common | DomainEvent, @Topic i EventPublisher, czyli neutralne kontrakty zdarzeń. | Brak Springa i Kafka. |
| lib:event:api | Fasada Event oraz publiczne klasy `Default...Publisher` i `Default...Listener`. | event:common, event:core i outbox:common. |
| lib:event:core | Routing, adaptery i abstrakcyjne bazy publisherów, z których dziedziczy API. | event:common, outbox:common, Spring i Kafka. |
| lib:outbox:common | Kontrakt writer’a outbox bez zależności od Springa. | event:common. |
| lib:outbox:api | Konfiguracja fasady PostgreSQL outbox. | outbox:common, outbox:core i event:api. |
| lib:outbox:core | Encje i repozytoria JPA, zapis outbox oraz recovery; Debezium publikuje CDC do Kafka. | outbox:common, lib:data, Spring transactions. |

~~~mermaid
flowchart BT
    api["event:api"] --> core["event:core"]
    api --> common["event:common"]
    core --> common
    api --> outboxCommon["outbox:common"]
    outboxApi["outbox:api"] --> outboxCore["outbox:core"]
    outboxApi --> api
    outboxApi --> outboxCommon["outbox:common"]
    outboxCore --> outboxCommon
    outboxCore --> data["lib:data"]
~~~

Moduł domenowy, który jedynie definiuje zdarzenie, używa event:common:

~~~kotlin
dependencies {
    api(project(":lib:event:common"))
}
~~~

Kod aplikacyjny, który publikuje zdarzenia, używa event:api. Moduł API
łączy neutralne kontrakty z implementacją core:

~~~kotlin
dependencies {
    implementation(project(":lib:event:api"))
    implementation(project(":lib:logger:core"))
}
~~~

W konfiguracji aplikacji zaimportuj publiczny punkt wejścia Eventu:

~~~java
import com.ravcube.jcube.lib.event.publisher.ConfigRoutingEventPublisher;
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({ConfigRoutingEventPublisher.class, LoggerConfiguration.class})
class EventConfiguration {
}
~~~

Ta konfiguracja rejestruje EventPublisher i routing listenerów. `LoggerConfiguration`
rejestruje domyślną implementację loggera z `logger:core`.
Jeżeli aplikacja korzysta z listenerów transportu Kafka, dołącz również ich
opcjonalną konfigurację:

~~~java
import com.ravcube.jcube.lib.event.config.ConfigKafkaEventListeners;
import org.springframework.context.annotation.Import;

@Import(ConfigKafkaEventListeners.class)
class EventKafkaConfiguration {
}
~~~

`ConfigKafkaEventListeners` jest potrzebna tylko wtedy, gdy profil `kafka` jest
aktywny i aplikacja ma listenery dziedziczące po `DefaultKafkaCommitListener`
lub `DefaultKafkaRollbackListener`. Dzięki temu samo użycie EventPublishera nie
uruchamia pustych kontenerów Kafka.

`event:common` zawiera neutralne kontrakty zdarzeń i routingowe SPI. Typ
`eventType()` jest jawny, więc common nie zależy od Springa. `event:core`
implementuje SPI i zawiera abstrakcyjne bazy publisherów; `event:api` udostępnia
gotowe klasy `Default...Publisher` i `Default...Listener` oraz składa fasadę z
core i common. Kod biznesowy nie powinien korzystać
bezpośrednio z adapterów Kafka.

## Pierwsze użycie

1. Zdefiniuj niezmienny typ zdarzenia i przypisz mu topic.
2. Zarejestruj publisher oraz listener dla potrzebnego sposobu dostarczenia.
3. Opublikuj zdarzenie wewnątrz transakcji przez EventPublisher.

~~~java
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.annotation.Topic;

@Topic("policy.created")
public record PolicyCreated(String policyId) implements DomainEvent {

    @Override
    public String getKey() {
        return policyId;
    }
}
~~~

Poniższa para obsługuje zdarzenie lokalnie po zatwierdzeniu transakcji:

~~~java
import com.ravcube.jcube.lib.event.listener.DefaultCommitListener;
import com.ravcube.jcube.lib.event.publisher.DefaultCommitPublisher;
import org.springframework.stereotype.Component;

@Component
class PolicyCreatedPublisher extends DefaultCommitPublisher<PolicyCreated> {
}

@Component
class PolicyCreatedListener extends DefaultCommitListener<PolicyCreated> {

    @Override
    public void on(PolicyCreated event) {
        // lokalna reakcja na utworzenie polisy
    }
}
~~~

~~~java
import com.ravcube.jcube.lib.event.api.EventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PolicyService {

    private final EventPublisher eventPublisher;

    PolicyService(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    void create(String policyId) {
        // zapis polisy
        eventPublisher.publish(new PolicyCreated(policyId));
    }
}
~~~

Jeżeli dla typu zdarzenia nie ma zarejestrowanego publishera, publikacja jest
pomijana. Publisher należy więc rejestrować razem z obsługą zdarzenia.

## Przepływ lokalny

~~~mermaid
sequenceDiagram
    participant Service as Serwis domenowy
    participant Publisher as EventPublisher
    participant Spring as Cykl transakcji
    participant Handler as Listener

    Service->>Publisher: publish(PolicyCreated)
    Publisher->>Spring: zdarzenie aplikacyjne
    Spring-->>Handler: AFTER_COMMIT
    Handler->>Handler: reakcja
~~~

DefaultCommitPublisher przekazuje zdarzenie do Spring, a
DefaultCommitListener otrzymuje je w fazie AFTER_COMMIT. Rollback nie uruchamia
takiego listenera. Dla zachowania związanego wyłącznie z rollbackiem użyj
DefaultRollbackPublisher i DefaultRollbackListener.

## Kafka

### Trwała publikacja przez outbox i Debezium

Do trwałej publikacji dodaj osobny moduł:

~~~kotlin
dependencies {
    implementation(project(":lib:outbox:api"))
}
~~~

Zaimportuj konfigurację i ustaw jawne pakiety typów zdarzeń:

~~~java
@Configuration
@Import(EventOutboxConfiguration.class)
class EventOutboxSetup {
}
~~~

~~~yaml
ravcube:
  event:
    outbox:
      trusted-event-packages: com.example.orders.event,com.example.payments.event
      schema: public
      event-table: ravcube_event_outbox
      attempt-table: ravcube_event_outbox_attempt
      recovery-interval-ms: 30000
      recovery-stale-after-seconds: 120
      connect:
        url: https://kafka-connect.example.com
        name: orders-outbox
        database-host: postgres.example.com
        database-port: 5432
        database-name: orders
        database-user: ${OUTBOX_DATABASE_USER}
        database-password: ${OUTBOX_DATABASE_PASSWORD}
        username: ${CONNECT_USERNAME:}
        password: ${CONNECT_PASSWORD:}
~~~

`schema`, `event-table` i `attempt-table` pozwalają wskazać schemat oraz nazwy
obu tabel. Domyślne wartości zachowują dotychczasowe nazwy. Identyfikatory muszą
składać się z małych liter, cyfr i `_`, a pierwszy znak musi być literą lub `_`.
Recovery uruchamia się co 30 sekund i odzyskuje próby starsze niż 120 sekund;
można zmienić te wartości właściwościami `recovery-interval-ms` oraz
`recovery-stale-after-seconds`.
Outbox definiuje encje JPA, a repozytoria korzystają z `lib:data:api`.
Skonfiguruj JPA tak, aby zarządzało schematem z encji (na przykład `update` w
środowisku developerskim). Po uruchomieniu Spring Boot outbox rejestruje lub
aktualizuje PostgreSQL Debezium Connector i Outbox Event Router w Kafka Connect.
Adres `connect.url` wskazuje REST API działającego Kafka Connect. Dane bazy w
`connect` muszą być osiągalne z sieci Kafka Connect. `username` i `password`
opcjonalnie włączają uwierzytelnianie HTTP Basic do REST API.
Connector obserwuje tabelę `ravcube_event_outbox`, odczytuje
zatwierdzone wpisy z WAL i publikuje je na topic zapisany w kolumnie
`aggregatetype`. Biblioteka nie uruchamia `KafkaTemplate` ani własnego pollera.

Zarejestruj publisher dla każdego typu, który ma być wysyłany:

~~~java
@Component
class OrderCreatedPublisher extends DefaultKafkaOutboxCommitPublisher<OrderCreated> {
}

@Component
class OrderAbortedPublisher extends DefaultKafkaOutboxRollbackPublisher<OrderAborted> {
}
~~~

Publikuj przez dotychczasowe `EventPublisher` wewnątrz transakcji:

~~~java
@Transactional
void create(UUID id) {
    orders.save(new Order(id));
    eventPublisher.publish(List.of(
            new OrderCreated(id),
            new OrderAborted(id)
    ));
}
~~~

`EventPublisher` pomija typ bez zarejestrowanego publishera, więc wtedy outbox
nie zapisuje niczego. Publisher commitowy zapisuje zdarzenie w tej samej
transakcji co zmianę biznesową. Publisher rollbackowy utrwala próbę przed
końcem transakcji: przy commit zamyka próbę bez wysyłki, a po rollbacku zapisuje
zdarzenie do outboxa. Recovery obsługuje awarię procesu między rollbackiem a
callbackiem Springa. Wymaga to połączenia do PostgreSQL dla niezależnej
transakcji rollbackowej; pula połączeń musi obsłużyć tę dodatkową transakcję
obok aktywnej transakcji biznesowej.

Outbox i repozytorium biznesowe muszą używać tej samej bazy i transakcji.
Aplikacja dostarcza sterownik PostgreSQL i `DataSource`; Kafka Connect wymaga
PostgreSQL logical decoding oraz uprawnień replication. Użytkownik connectora
musi mieć też dostęp do tabeli i uprawnienia do utworzenia publikacji lub dostęp
do publikacji przygotowanej dla niego. Nazwa `connect.name` musi być unikalna
w klastrze Connect i wspólna dla replik obsługujących tę samą tabelę. Składa się
z małych liter, cyfr i `-`, zaczyna się literą i ma najwyżej 63 znaki. Outbox
tworzy z niej nazwę slotu i publikacji, zamieniając `-` na `_`.
Przy niedostępnym Connect outbox ponawia rejestrację w tle co 30 sekund.
Aplikacja może w tym czasie zapisywać zdarzenia. Monitoruj stan connectora
w Kafka Connect po przyjęciu konfiguracji. Przy postoju connectora
slot replikacji utrzymuje wymagane WAL, dlatego trzeba monitorować miejsce na
dysku i retencję. Debezium odczytuje tylko zatwierdzone zmiany i wznawia pracę
od zapisanego offsetu. Wiadomości mogą być dostarczone ponownie, więc konsument
powinien deduplikować po nagłówku `id`.
Tabela outbox rośnie, dlatego środowisko powinno okresowo usuwać stare wpisy i
zakończone próby po przyjętej retencji, z uwzględnieniem stanu offsetu
Connectora.

Outbox ustawia `pgoutput`, obserwuje wyłącznie `<schema>.<event-table>` i kieruje
wiadomości na topic z `aggregatetype`. Przy istniejącej zgodnej konfiguracji
pozostawia connector bez zmian. Kafka Connect musi mieć zainstalowany plugin
Debezium PostgreSQL oraz obsługę Outbox Event Router.

Blokady `PESSIMISTIC_WRITE` na tabeli prób są blokadami wierszy PostgreSQL.
Obowiązują więc między instancjami i mikroserwisami podłączonymi do tej samej
bazy i tabeli, o ile blokują ten sam wiersz w otwartej transakcji. Zwykły odczyt
nie blokuje wiersza; tabela zdarzeń jest append-only, a Debezium czyta zatwierdzone
zmiany z WAL i nie korzysta z tych blokad. Jeśli inny mikroserwis ma współdzielić
odzyskiwanie prób, musi wskazywać ten sam `schema` i `attempt-table`.

### Bezpośrednia publikacja — stara ścieżka

`DefaultKafkaPublisher` i `DefaultKafkaRollbackPublisher` pozostają dla zgodności,
ale są oznaczone `@Deprecated`. Callback Springa wysyła do Kafka bez trwałego
zapisu pośredniego, więc awaria procesu może zgubić wiadomość. Zastąp je
`DefaultKafkaOutboxCommitPublisher` i `DefaultKafkaOutboxRollbackPublisher` z
`lib:outbox:api`; publikacja nadal przechodzi przez `EventPublisher`.

Kafka włączasz profilem kafka:

~~~yaml
spring:
  profiles:
    active: kafka
~~~

Dla komunikacji przez Kafka rejestruj publisher oraz listener w tym profilu:

~~~java
import com.ravcube.jcube.lib.event.listener.DefaultKafkaCommitListener;
import com.ravcube.jcube.lib.event.publisher.DefaultKafkaPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("kafka")
class PolicyCreatedKafkaPublisher extends DefaultKafkaPublisher<PolicyCreated> {
}

@Component
@Profile("kafka")
class PolicyCreatedKafkaListener extends DefaultKafkaCommitListener<PolicyCreated> {

    @Override
    public void on(PolicyCreated event) {
        // reakcja po odbiorze rekordu Kafka
    }
}
~~~

Dla `KAFKA_AFTER_COMMIT` zdarzenie outbox jest publikowane po zatwierdzeniu
transakcji na topic `<wartość @Topic>.commit`. `DomainEvent.getKey()` jest
kluczem rekordu Kafka; domyślnie zwraca pusty łańcuch. Nadpisz go, gdy
partycjonowanie lub kolejność dla konkretnej encji mają znaczenie.

~~~mermaid
sequenceDiagram
    participant Service as Serwis domenowy
    participant DB as PostgreSQL
    participant Debezium as Kafka Connect
    participant Kafka as Kafka
    participant Handler as Listener Kafka

    Service->>DB: EventPublisher + zapis outbox
    DB-->>Debezium: commit, odczyt WAL
    Debezium->>Kafka: policy.created.commit
    Kafka-->>Handler: PolicyCreated
~~~

| Sposób dostarczenia | Publisher | Listener | Moment wywołania / topic |
| --- | --- | --- | --- |
| Lokalnie po commit | DefaultCommitPublisher | DefaultCommitListener | AFTER_COMMIT w tej samej JVM. |
| Lokalnie po rollbacku | DefaultRollbackPublisher | DefaultRollbackListener | AFTER_ROLLBACK w tej samej JVM. |
| Kafka outbox po commit | DefaultKafkaOutboxCommitPublisher | DefaultKafkaCommitListener | `<topic>.commit` po zatwierdzeniu transakcji, przez Debezium. |
| Kafka outbox po rollbacku | DefaultKafkaOutboxRollbackPublisher | DefaultKafkaRollbackListener | `<topic>.rollback` po wycofaniu transakcji, przez Debezium. |
| Kafka bez outbox — deprecated | DefaultKafkaPublisher | DefaultKafkaCommitListener | `<topic>.commit` przez bezpośredni callback Springa. |
| Kafka bez outbox — deprecated | DefaultKafkaRollbackPublisher | DefaultKafkaRollbackListener | `<topic>.rollback` przez bezpośredni callback Springa. |

Domyślna grupa konsumentów Eventu, event-core-kafka, obsługuje zwykłe zdarzenia
konkurencyjnie; nie jest mechanizmem broadcastu do każdego poda. Stream używa
Redis Pub/Sub dla refreshy SSE, więc nie zmienia routingu Event ani grup Kafka.

## Konfiguracja Kafka i jej właściciel

event:core jest właścicielem wspólnych domyślnych ustawień Kafka w
application-kafka.yml. Aplikacja ustawia połączenie z własnym brokerem, na
przykład spring.kafka.bootstrap-servers. Stream nie nadpisuje tej konfiguracji
i nie używa Event/Kafka do refreshy SSE.

| Właściwość | Domyślna wartość |
| --- | --- |
| ravcube.kafka.listener.auto-startup | true dla profilu kafka |
| ravcube.kafka.listener.missing-topics-fatal | false |
| ravcube.kafka.consumer.group-id | event-core-kafka |
| ravcube.kafka.consumer.auto-offset-reset | latest |
| ravcube.kafka.consumer.trusted-packages | * |

Serializacja producenta i deserializacja konsumenta są domyślnie oparte o
Springowy JSON. W produkcji zawęź ravcube.kafka.consumer.trusted-packages do
pakietów zdarzeń aplikacji; wartość * jest zgodna wstecznie, lecz zbyt szeroka.

## Zgodność migracji

DomainEvent, @Topic i EventPublisher zachowały nazwy pakietów. Moduł domenowy
zależy od event:common. Aplikacja używa event:api, który dostarcza gotowe klasy
publisherów i listenerów oraz runtime z event:core.
Kontrakt EventPublisher znajduje się w
`com.ravcube.jcube.lib.event.api.EventPublisher`.

Niskopoziomowe SPI routingu należy do event:common. Implementacje
AbstractEventListener i AbstractEventPublisher podają jawnie `eventType()`;
dzięki temu kontrakty nie potrzebują Springa. W typowych przypadkach wystarczą
gotowe klasy Default...Publisher i Default...Listener z event:api.

## Kod źródłowy

- [Kontrakty](../../../lib/event/common)
- [Klasy publiczne](../../../lib/event/api)
- [Implementacja routingu](../../../lib/event/core)
- [Konfiguracja Outbox](../../../lib/outbox)
