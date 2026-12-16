# Elasticsearch

Uruchamia Elasticsearch dla testów indeksowania i wyszukiwania.

## Użycie w repozytorium

```kotlin
dependencies {
    testImplementation(project(":test:elasticsearch"))
}
```

Aktywuj profil biblioteki i profil testowy.

```java
import static com.ravcube.jcube.test.elasticsearch.ElasticsearchTestProfiles.TEST_ELASTICSEARCH_PROFILE;

@SpringBootTest
@ActiveProfiles({"elasticsearch", TEST_ELASTICSEARCH_PROFILE})
class IntegrationTest {}
```

Profil testowy dostarcza adres połączenia. Wymaga działającego środowiska kontenerowego.
