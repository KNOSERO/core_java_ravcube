# Elasticsearch

Uruchamia usługę Elasticsearch na potrzeby testów integracyjnych. Użyj z biblioteką Search.

## Instalacja

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:elasticsearch")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>elasticsearch</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

Wersję ustala [BOM JCube](../getting-started/index.md).

## Profil i test

~~~java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static com.ravcube.jcube.test.elasticsearch.ElasticsearchTestProfiles.TEST_ELASTICSEARCH_PROFILE;

@SpringBootTest
@ActiveProfiles({"elasticsearch", TEST_ELASTICSEARCH_PROFILE})
class IntegrationTest {
    // Wstrzyknij serwis aplikacji i sprawdź jego zachowanie.
}
~~~

Profil `elasticsearch` wybiera konfigurację biblioteki. Stała aktywuje profil testowy, który uruchamia kontener i ustawia połączenie. Wymagany jest Docker lub zgodne środowisko.

## Ustawienia

Własny obraz możesz wskazać przez `ravcube.testcontainers.elasticsearch.image`, na przykład w `application-test-elasticsearch.yml`.

~~~yaml
ravcube:
  testcontainers:
    elasticsearch:
      image: docker.elastic.co/elasticsearch/elasticsearch:8.14.3
~~~
