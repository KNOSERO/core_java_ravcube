# Outbox

Zapisuje zdarzenia w PostgreSQL. Debezium odczytuje zatwierdzone wpisy i wysyła je do Kafka.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.outbox:api")
    implementation("com.ravcube.jcube.lib.event:api")
    implementation("com.ravcube.jcube.lib.logger:api")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.outbox</groupId>
  <artifactId>api</artifactId>
</dependency>
<dependency>
  <groupId>com.ravcube.jcube.lib.event</groupId>
  <artifactId>api</artifactId>
</dependency>
<dependency>
  <groupId>com.ravcube.jcube.lib.logger</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Zależności i konfiguracja

Dodaj również [Event](event.md) i [Logger](logger.md). Skonfiguruj źródło danych Spring Boot, Kafka Connect z konektorem PostgreSQL Debezium oraz logiczną replikację PostgreSQL.

~~~java
import com.ravcube.jcube.lib.event.outbox.EventOutboxConfiguration;
import com.ravcube.jcube.lib.event.publisher.ConfigRoutingEventPublisher;
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({EventOutboxConfiguration.class, ConfigRoutingEventPublisher.class,
        LoggerConfiguration.class})
class OutboxConfiguration {}
~~~

## Publisher

~~~java
import com.ravcube.jcube.lib.event.outbox.DefaultKafkaOutboxCommitPublisher;
import org.springframework.stereotype.Component;

@Component
class OrderOutboxPublisher extends DefaultKafkaOutboxCommitPublisher<OrderCreated> {}
~~~

Zdarzenie `OrderCreated` zdefiniuj jak w [Event](event.md). Wywołaj `EventPublisher.publish` w transakcji zapisu.

## Więcej

- [Konfiguracja Debezium i tabel](outbox/configuration.md)

## Testy integracyjne

- [PostgreSQL w testach](../test-modules/postgresql.md)
- [Kafka w testach](../test-modules/kafka.md)
