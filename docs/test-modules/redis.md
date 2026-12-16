# Redis

Uruchamia Redis i ustawia połączenie dla testów cache lub Pub/Sub.

## Użycie w repozytorium

```kotlin
dependencies {
    testImplementation(project(":test:redis"))
}
```

Aktywuj profil biblioteki i profil testowy.

```java
import static com.ravcube.jcube.test.redis.RedisTestProfiles.TEST_REDIS_PROFILE;

@SpringBootTest
@ActiveProfiles({"redis", TEST_REDIS_PROFILE})
class IntegrationTest {}
```

Profil testowy dostarcza adres połączenia. Wymaga działającego środowiska kontenerowego.
