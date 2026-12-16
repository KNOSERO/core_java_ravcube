# PostgreSQL

Udostępnia bazę PostgreSQL dla testów repozytoriów i transakcji.

## Użycie w repozytorium

```kotlin
dependencies {
    testImplementation(project(":test:postgresql"))
}
```

Aktywuj profil biblioteki i profil testowy.

```java
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;

@SpringBootTest
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
class IntegrationTest {}
```

Profil testowy dostarcza adres połączenia. Wymaga działającego środowiska kontenerowego.
