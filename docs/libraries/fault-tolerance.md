# Odporność

Konfiguruje mechanizm circuit breaker dla wywołań usług przez OpenFeign.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.fault-tolerance:core")
}
```

Wersję biblioteki ustala [BOM JCube](../getting-started/index.md).

## Użycie

Włącz profil `fault-tolerance`. Jeżeli korzystasz z Eureka, aktywuj oba profile.

```yaml
spring:
  profiles:
    active: eureka,fault-tolerance
```

Po serii błędów mechanizm może czasowo wstrzymać wywołania. Progi i czas oczekiwania ustawisz przez `ravcube.fault-tolerance.circuitbreaker.*`.
