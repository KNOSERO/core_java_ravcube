# Pub/Sub

Stream wykorzystuje Pub/Sub do przekazywania sygnałów odświeżenia między instancjami. Zobacz [Stream](stream.md).

Rozsyła tekstowe sygnały pomiędzy aktywnymi subskrybentami Redis.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.pubsub:api")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.pubsub</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.pubsub.PubSubApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(PubSubApiConfiguration.class)
class PubSubConfiguration {}
~~~

Włącz profil `redis`. Ustaw połączenie według [Cache](cache/redis.md).

## Publikacja i odbiór

Wstrzyknij `PubSubPublisher` i wyślij wiadomość.

~~~java
long notified = publisher.publish("orders.changed", orderId);
~~~

Zarejestruj odbiorcę jako bean.

~~~java
import com.ravcube.jcube.lib.pubsub.PubSubMessageHandler;
import org.springframework.stereotype.Component;

@Component
class OrdersHandler implements PubSubMessageHandler {
    public String channel() { return "orders.changed"; }
    public void onMessage(String message) { /* odśwież dane */ }
}
~~~

Redis Pub/Sub dostarcza wiadomości aktywnym odbiorcom. Po rozłączeniu odbiorca może stracić sygnał.

## Testy integracyjne

- [Redis w testach](../test-modules/redis.md)
