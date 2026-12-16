# Pub/Sub

Rozsyła tekstowe sygnały do aktywnych subskrybentów Redis. Włącz profil `redis` i zaimportuj `PubSubApiConfiguration`.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.pubsub:api:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

```java
import com.ravcube.jcube.lib.pubsub.PubSubApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(PubSubApiConfiguration.class)
class MessagingConfiguration {}
```

Wstrzyknij `PubSubPublisher` i wyślij wiadomość.

```java
publisher.publish("orders.changed", orderId);
```

Aby odbierać wiadomości, zarejestruj bean implementujący `PubSubMessageHandler`. Redis Pub/Sub nie odtwarza wiadomości pominiętych podczas rozłączenia.
