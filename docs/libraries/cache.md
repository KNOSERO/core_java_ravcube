# Cache

`CacheStore` zapisuje i odczytuje wartości. Domyślnie korzysta z pamięci aplikacji. Profil `redis` włącza Redis.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.cache:api")
}
```

Wersję biblioteki ustala [BOM JCube](../getting-started/index.md).

## Użycie

Dodaj `@ComponentScan(basePackageClasses = CacheStore.class)` do klasy
`@Configuration`, aby Spring wykrył implementację.

```java
cache.put("product:" + id, product, Duration.ofMinutes(5));
Optional<Product> found = cache.get("product:" + id, Product.class);
```

Wstrzyknij `CacheStore` do serwisu. Przy Redis wartości muszą obsługiwać serializację Javy. Ustaw połączenie przez `spring.data.redis.*` lub właściwości `ravcube.redis.*`.
