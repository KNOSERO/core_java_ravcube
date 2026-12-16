# Kafka

Uruchamia broker Kafka i ustawia adres dla producentów i konsumentów.

## Użycie w repozytorium

```kotlin
dependencies {
    testImplementation(project(":test:kafka"))
}
```

Aktywuj profil biblioteki i profil testowy.

```java
import static com.ravcube.jcube.test.kafka.KafkaTestProfiles.TEST_KAFKA_PROFILE;

@SpringBootTest
@ActiveProfiles({"kafka", TEST_KAFKA_PROFILE})
class IntegrationTest {}
```

Profil testowy dostarcza adres połączenia. Wymaga działającego środowiska kontenerowego.
