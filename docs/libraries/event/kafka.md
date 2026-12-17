# Kafka i trwała publikacja

Włącz profil `kafka` i zaimportuj `ConfigKafkaEventListeners` z pakietu `com.ravcube.jcube.lib.event.config` obok konfiguracji [Event](../event.md).

~~~yaml
spring:
  profiles:
    active: kafka
  kafka:
    bootstrap-servers: ${KAFKA_SERVERS:localhost:9092}
ravcube:
  kafka:
    consumer:
      group-id: orders
      trusted-packages: com.example.orders.events
~~~

Dla trwałej publikacji dodaj [Outbox](../outbox.md) i zarejestruj `DefaultKafkaOutboxCommitPublisher` lub `DefaultKafkaOutboxRollbackPublisher`. Temat pochodzi z `@Topic` zdarzenia.

Bez Outbox bezpośrednia publikacja może utracić wiadomość, gdy proces zakończy się przed potwierdzeniem Kafka. Klasy bezpośredniej publikacji są oznaczone jako przestarzałe.

W Spring Boot 4 aplikacja korzystająca z automatycznej konfiguracji Kafka potrzebuje również `org.springframework.boot:spring-boot-kafka`.
