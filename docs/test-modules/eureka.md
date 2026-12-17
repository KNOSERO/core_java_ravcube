# Eureka

Uruchamia usługę Eureka na potrzeby testów integracyjnych. Użyj z biblioteką Eureka.

## Instalacja

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:eureka")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>eureka</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

Wersję ustala [BOM JCube](../getting-started/index.md).

## Profil i test

~~~java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static com.ravcube.jcube.test.eureka.EurekaTestProfiles.TEST_EUREKA_PROFILE;

@SpringBootTest
@ActiveProfiles({"eureka", TEST_EUREKA_PROFILE})
class IntegrationTest {
    // Wstrzyknij serwis aplikacji i sprawdź jego zachowanie.
}
~~~

Profil `eureka` wybiera konfigurację biblioteki. Stała aktywuje profil testowy, który uruchamia kontener i ustawia połączenie. Wymagany jest Docker lub zgodne środowisko.

## Ustawienia

Własny obraz możesz wskazać przez `ravcube.testcontainers.eureka.image`, na przykład w `application-test-eureka.yml`.

~~~yaml
ravcube:
  testcontainers:
    eureka:
      image: ${EUREKA_TEST_IMAGE}
~~~
