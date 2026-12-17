# Redis

Uruchamia usługę Redis na potrzeby testów integracyjnych. Użyj z biblioteką Cache lub Pub/Sub.

## Instalacja

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:redis")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>redis</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

Wersję ustala [BOM JCube](../getting-started/index.md).

## Profil i test

~~~java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static com.ravcube.jcube.test.redis.RedisTestProfiles.TEST_REDIS_PROFILE;

@SpringBootTest
@ActiveProfiles({"redis", TEST_REDIS_PROFILE})
class IntegrationTest {
    // Wstrzyknij serwis aplikacji i sprawdź jego zachowanie.
}
~~~

Profil `redis` wybiera konfigurację biblioteki. Stała aktywuje profil testowy, który uruchamia kontener i ustawia połączenie. Wymagany jest Docker lub zgodne środowisko.

Po zaimportowaniu konfiguracji Cache w aplikacji test może sprawdzić zapis i odczyt.

~~~java
import com.ravcube.jcube.lib.cache.CacheStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Dodaj do klasy testowej z @SpringBootTest i @ActiveProfiles powyżej
@Autowired CacheStore cache;

@Test
void storesValue() {
    cache.put("order:42", "paid");
    assertEquals("paid", cache.get("order:42", String.class).orElseThrow());
    cache.delete("order:42");
}
~~~

## Ustawienia

Własny obraz możesz wskazać przez `ravcube.testcontainers.redis.image`, na przykład w `application-test-redis.yml`.

~~~yaml
ravcube:
  testcontainers:
    redis:
      image: redis:7.2-alpine
~~~
