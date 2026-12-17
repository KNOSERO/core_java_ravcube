# PostgreSQL

Uruchamia usługę PostgreSQL na potrzeby testów integracyjnych. Użyj z biblioteką Data lub Outbox.

## Instalacja

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:postgresql")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>postgresql</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

Wersję ustala [BOM JCube](../getting-started/index.md).

## Profil i test

~~~java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static com.ravcube.jcube.test.postgresql.PostgresqlTestProfiles.TEST_POSTGRESQL_PROFILE;

@SpringBootTest
@ActiveProfiles({"postgresql", TEST_POSTGRESQL_PROFILE})
class IntegrationTest {
    // Wstrzyknij serwis aplikacji i sprawdź jego zachowanie.
}
~~~

Profil `test-postgresql` uruchamia konfigurację źródła danych dla testu. Profil `postgresql` możesz wykorzystać do ustawień własnej aplikacji. Wymagany jest Docker lub zgodne środowisko.

Jeżeli aplikacja używa Spring JDBC lub JPA, możesz sprawdzić połączenie przez `JdbcTemplate`.

~~~java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.assertEquals;

// Dodaj do klasy testowej z @SpringBootTest i @ActiveProfiles powyżej
@Autowired JdbcTemplate jdbc;

@Test
void connectsToDatabase() {
    assertEquals(Integer.valueOf(1), jdbc.queryForObject("select 1", Integer.class));
}
~~~

Profil testowy konfiguruje źródło danych JDBC i ustawienie Hibernate `create-drop`. Przy jednoczesnym profilu `test-kafka` kontener PostgreSQL jest dostępny we wspólnej sieci kontenerowej.
