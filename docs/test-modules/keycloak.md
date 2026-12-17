# Keycloak

Uruchamia usługę Keycloak na potrzeby testów integracyjnych. Użyj z biblioteką Security.

## Instalacja

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:keycloak")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>keycloak</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

Wersję ustala [BOM JCube](../getting-started/index.md).

## Profil i test

~~~java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static com.ravcube.jcube.test.keycloak.KeycloakTestProfiles.TEST_KEYCLOAK_PROFILE;

@SpringBootTest
@ActiveProfiles({"keycloak", TEST_KEYCLOAK_PROFILE})
class IntegrationTest {
    // Wstrzyknij serwis aplikacji i sprawdź jego zachowanie.
}
~~~

Profil `keycloak` wybiera konfigurację biblioteki. Stała aktywuje profil testowy, który uruchamia kontener i ustawia połączenie. Wymagany jest Docker lub zgodne środowisko.

## Ustawienia

Własny obraz możesz wskazać przez `ravcube.testcontainers.keycloak.image`, na przykład w `application-test-keycloak.yml`.

~~~yaml
ravcube:
  testcontainers:
    keycloak:
      image: quay.io/keycloak/keycloak:26.0.7
~~~
