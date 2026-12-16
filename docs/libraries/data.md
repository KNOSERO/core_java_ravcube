# Data

Pomaga budować repozytoria JPA i wyszukiwać dane przez QueryDSL oraz Blaze Entity Views.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.data:api")
}
```

Wersję biblioteki ustala [BOM JCube](../getting-started/index.md).

## Użycie

```java
import com.ravcube.jcube.lib.data.repository.GenericRepository;

interface PolicyRepository extends GenericRepository<Policy, Long> {}
```

Encja `Policy` powinna implementować `EntityClass<Long>`. Dodaj
`@Import(BlazeConfig.class)` do konfiguracji Spring i ustaw
`ravcube.data.base-packages` na pakiet repozytoriów i widoków aplikacji.
