# Search

Udostępnia repozytoria i zapytania do Elasticsearch. Włącz profil `elasticsearch` i skonfiguruj `ravcube.search.uris`.

Dodaj `@ComponentScan("com.ravcube.jcube.lib.search")` do konfiguracji Spring
i ustaw `ravcube.search.base-packages` na pakiet repozytoriów aplikacji.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.search:api:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

```java
interface PolicySearchRepository extends GenericSearchRepository<PolicyDocument, String> {}
```

W serwisie dziedziczącym po `SearchService` możesz wyszukać dokumenty.

```java
var active = findAll(q -> q.term("status", "ACTIVE"));
```
