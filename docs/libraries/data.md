# Data

Ułatwia tworzenie repozytoriów JPA, zapytań QueryDSL i widoków Blaze Entity Views.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.data:api")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.data</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.data.config.BlazeConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(BlazeConfig.class)
class DataConfiguration {}
~~~

Ustaw pakiet zawierający repozytoria i widoki aplikacji.

~~~yaml
ravcube:
  data:
    base-packages: com.example.orders
~~~

Skonfiguruj źródło danych Spring Boot. Encja może implementować `EntityClass<ID>`, jeśli chcesz korzystać z `GenericService`.

## Repozytorium

~~~java
import com.ravcube.jcube.lib.data.repository.GenericRepository;

interface OrderRepository extends GenericRepository<Order, Long> {}
~~~

Repozytorium dziedziczy operacje Spring Data JPA i obsługę predykatów QueryDSL. `Order` jest encją JPA aplikacji.

## Więcej

- [Zapytania i serwis](data/queries.md)
- [Widoki i zależności Hibernate](data/views.md)

## Testy integracyjne

- [PostgreSQL w testach](../test-modules/postgresql.md)
