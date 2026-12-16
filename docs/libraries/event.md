# Event

Przekazuje zdarzenia lokalnie po zakończeniu transakcji lub przez Kafka. Do trwałej publikacji użyj [Outbox](outbox.md).

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.event:api:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

Zdefiniuj zdarzenie.

```java
import com.ravcube.jcube.lib.event.DomainEvent;
import com.ravcube.jcube.lib.event.annotation.Topic;

@Topic("policy.created")
record PolicyCreated(String id) implements DomainEvent {
    public String getKey() { return id; }
}
```

Zaimportuj konfigurację publikacji do aplikacji Spring.

```java
import com.ravcube.jcube.lib.event.publisher.ConfigRoutingEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(ConfigRoutingEventPublisher.class)
class EventConfiguration {}
```

Zarejestruj publisher oraz listener jako beany Spring.

```java
import com.ravcube.jcube.lib.event.listener.DefaultCommitListener;
import com.ravcube.jcube.lib.event.publisher.DefaultCommitPublisher;
import org.springframework.stereotype.Component;

@Component
class PolicyPublisher extends DefaultCommitPublisher<PolicyCreated> {}

@Component
class PolicyListener extends DefaultCommitListener<PolicyCreated> {
    @Override
    public void on(PolicyCreated event) {
        // Obsługa po zatwierdzeniu transakcji
    }
}
```

W serwisie wstrzyknij `EventPublisher` i opublikuj zdarzenie w transakcji.

```java
@Transactional
void create(String id) {
    // Zapis polisy
    eventPublisher.publish(new PolicyCreated(id));
}
```
