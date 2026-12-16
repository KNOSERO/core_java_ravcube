# Common

`UniqueIndex` tworzy niemodyfikowalną mapę i zgłasza błąd przy powtórzonym kluczu.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib:common:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

```java
import com.ravcube.jcube.lib.common.collection.UniqueIndex;

var handlersByName = UniqueIndex.by(handlers, Handler::name, "Powtórzona nazwa: ");
```
