# Logger

Udostępnia wspólny interfejs logowania z domyślną implementacją Spring.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.logger:api:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

Zaimportuj `LoggerConfiguration` i wstrzyknij `LoggerFactory` do serwisu.

```java
var logger = loggerFactory.getLogger(OrderService.class);
logger.info("Utworzono zamówienie {}", orderId);
```

Nie zapisuj w logach tokenów ani danych wrażliwych.
