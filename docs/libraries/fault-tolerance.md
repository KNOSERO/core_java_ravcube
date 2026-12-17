# Odporność

Konfiguruje circuit breaker dla wywołań OpenFeign.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.fault-tolerance:core")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.fault-tolerance</groupId>
  <artifactId>core</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

Włącz profil `fault-tolerance`. Jeżeli korzystasz z Eureka, aktywuj oba profile.

~~~yaml
spring:
  profiles:
    active: eureka,fault-tolerance
ravcube:
  fault-tolerance:
    circuitbreaker:
      failure-rate-threshold: 50
      wait-duration-in-open-state: 10s
~~~

Po przekroczeniu progu błędów mechanizm czasowo otwiera obwód. Dla klienta Feign możesz zdefiniować fallback zgodnie z konfiguracją Spring Cloud.
