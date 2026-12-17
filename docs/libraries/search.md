# Search

Udostępnia repozytoria Elasticsearch oraz predykaty wyszukiwania.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.search:api")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.search</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.search.config.SearchApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SearchApiConfiguration.class)
class SearchConfiguration {}
~~~

Włącz profil `elasticsearch` i wskaż pakiet repozytoriów.

~~~yaml
spring:
  profiles:
    active: elasticsearch
ravcube:
  search:
    base-packages: com.example.orders.search
    uris: http://localhost:9200
~~~

## Repozytorium

~~~java
import com.ravcube.jcube.lib.search.repository.GenericSearchRepository;

interface OrderSearchRepository extends GenericSearchRepository<OrderDocument, String> {}
~~~

`OrderDocument` to dokument aplikacji oznaczony adnotacjami Spring Data Elasticsearch.

## Więcej

- [Predykaty wyszukiwania](search/queries.md)

## Testy integracyjne

- [Elasticsearch w testach](../test-modules/elasticsearch.md)
