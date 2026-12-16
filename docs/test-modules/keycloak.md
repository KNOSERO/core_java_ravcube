# Keycloak

Uruchamia Keycloak dla testów tokenów i zabezpieczeń.

## Użycie w repozytorium

```kotlin
dependencies {
    testImplementation(project(":test:keycloak"))
}
```

Aktywuj profil biblioteki i profil testowy.

```java
import static com.ravcube.jcube.test.keycloak.KeycloakTestProfiles.TEST_KEYCLOAK_PROFILE;

@SpringBootTest
@ActiveProfiles({"keycloak", TEST_KEYCLOAK_PROFILE})
class IntegrationTest {}
```

Profil testowy dostarcza adres połączenia. Wymaga działającego środowiska kontenerowego.
