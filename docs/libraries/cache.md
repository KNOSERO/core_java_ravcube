# Cache

Przechowuje wartości lokalnie lub we współdzielonym Redisie.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.cache:api")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.cache</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(CacheApiConfiguration.class)
class CacheConfiguration {}
~~~

Bez profilu `redis` każda instancja ma własną pamięć. Profil `redis` wybiera magazyn Redis.

## Zapis i odczyt

~~~java
import com.ravcube.jcube.lib.cache.CacheStore;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Optional;

@Service
class ProductCache {
    private final CacheStore cache;

    ProductCache(CacheStore cache) {
        this.cache = cache;
    }

    void save(String id, String name) {
        cache.put("product:" + id, name, Duration.ofMinutes(5));
    }

    Optional<String> find(String id) {
        return cache.get("product:" + id, String.class);
    }
}
~~~

## Więcej

- [Redis i profile](cache/redis.md)
- [Operacje na kluczach](cache/operations.md)

## Testy integracyjne

- [Redis w testach](../test-modules/redis.md)
