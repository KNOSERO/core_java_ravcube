# Eureka

Rejestruje usługę w Eureka i pozwala odkrywać inne usługi po nazwie.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.eureka:api")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.eureka</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

Włącz profil `eureka` i ustaw adres serwera.

~~~yaml
spring:
  application:
    name: orders
  profiles:
    active: eureka
ravcube:
  eureka:
    default-zones: http://localhost:8761/eureka/
~~~

Przy uruchomieniu klient rejestruje usługę i pobiera rejestr. W aplikacji z OpenFeign możesz wskazać nazwę usługi w `@FeignClient(name = "payments")`. Dodaj konfigurację klientów Feign w aplikacji.

## Testy integracyjne

- [Eureka w testach](../test-modules/eureka.md)
