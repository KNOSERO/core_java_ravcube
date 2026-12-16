# Eureka

Uruchamia serwer Eureka dla testów rejestracji i odkrywania usług.

## Użycie w repozytorium

```kotlin
dependencies {
    testImplementation(project(":test:eureka"))
}
```

Aktywuj profil biblioteki i profil testowy.

```java
import static com.ravcube.jcube.test.eureka.EurekaTestProfiles.TEST_EUREKA_PROFILE;

@SpringBootTest
@ActiveProfiles({"eureka", TEST_EUREKA_PROFILE})
class IntegrationTest {}
```

Profil testowy dostarcza adres połączenia. Wymaga działającego środowiska kontenerowego.
