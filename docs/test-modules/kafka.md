# Kafka

Uruchamia usługę Kafka na potrzeby testów integracyjnych. Użyj z biblioteką Event lub Outbox.

## Instalacja

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:kafka")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>kafka</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

Wersję ustala [BOM JCube](../getting-started/index.md).

## Profil i test

~~~java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static com.ravcube.jcube.test.kafka.KafkaTestProfiles.TEST_KAFKA_PROFILE;

@SpringBootTest
@ActiveProfiles({"kafka", TEST_KAFKA_PROFILE})
class IntegrationTest {
    // Wstrzyknij serwis aplikacji i sprawdź jego zachowanie.
}
~~~

Profil `kafka` wybiera konfigurację biblioteki. Stała aktywuje profil testowy, który uruchamia kontener i ustawia połączenie. Wymagany jest Docker lub zgodne środowisko.

W aplikacji Spring Boot 4 dodaj też `org.springframework.boot:spring-boot-kafka`
do zależności testowych, jeśli test uruchamia automatyczną konfigurację Kafka.
Wersję ustala BOM Spring Boot aplikacji.

## Test Outbox z PostgreSQL

Dodaj także [moduł PostgreSQL](postgresql.md). Aktywuj oba profile testowe, aby kontenery mogły komunikować się we wspólnej sieci.

~~~java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static com.ravcube.jcube.test.kafka.KafkaTestProfiles.TEST_KAFKA_PROFILE;
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;

@SpringBootTest
@ActiveProfiles({"kafka", "postgresql", TEST_KAFKA_PROFILE, TEST_POSTGRESQL_PROFILE})
class OutboxIntegrationTest {}
~~~

Skonfiguruj również Kafka Connect z Debezium zgodnie z [Outbox](../libraries/outbox/configuration.md). Moduły Kafka i PostgreSQL uruchamiają odpowiednie usługi.

## Ustawienia

Własny obraz możesz wskazać przez `ravcube.testcontainers.kafka.image`, na przykład w `application-test-kafka.yml`.

~~~yaml
ravcube:
  testcontainers:
    kafka:
      image: confluentinc/cp-kafka:7.7.0
~~~
