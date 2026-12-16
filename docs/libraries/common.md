# Common

`UniqueIndex` tworzy niemodyfikowalną mapę i zgłasza błąd przy powtórzonym kluczu.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib:common")
}
```

Wersję biblioteki ustala [BOM JCube](../getting-started/index.md).

## Użycie

```java
import com.ravcube.jcube.lib.common.collection.UniqueIndex;

var handlersByName = UniqueIndex.by(handlers, Handler::name, "Powtórzona nazwa: ");
```
