# Outbox

Zapisuje zdarzenia w PostgreSQL. Debezium odczytuje zatwierdzone wpisy i publikuje je do Kafka.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.outbox:api:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

Outbox korzysta z [Event](event.md). Dodaj też
`com.ravcube.jcube.lib.logger:api` w tej samej wersji i zaimportuj konfigurację.

```java
import com.ravcube.jcube.lib.event.outbox.EventOutboxConfiguration;
import com.ravcube.jcube.lib.event.publisher.ConfigRoutingEventPublisher;
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({EventOutboxConfiguration.class, ConfigRoutingEventPublisher.class, LoggerConfiguration.class})
class OutboxConfiguration {}
```

Dla zdarzenia zdefiniowanego w [Event](event.md) zarejestruj bean.

```java
@Component
class PolicyOutboxPublisher extends DefaultKafkaOutboxCommitPublisher<PolicyCreated> {}
```

Publikuj przez `EventPublisher` wewnątrz transakcji. Skonfiguruj źródło danych oraz połączenie z Kafka Connect w `ravcube.event.outbox.connect`. PostgreSQL musi obsługiwać logiczną replikację, a Kafka Connect mieć wtyczkę Debezium PostgreSQL.

Przykładowe ustawienia połączenia dostosuj do środowiska.

```yaml
ravcube:
  event:
    outbox:
      trusted-event-packages: com.example.orders.events
      connect:
        url: http://localhost:8083
        name: orders-outbox
        database-host: postgres
        database-name: orders
        database-user: ${OUTBOX_DATABASE_USER}
        database-password: ${OUTBOX_DATABASE_PASSWORD}
```
