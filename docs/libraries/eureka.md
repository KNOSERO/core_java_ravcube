# Eureka

Rejestruje usługę w Eureka i pozwala odkrywać inne usługi po nazwie.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.eureka:api:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

Włącz profil `eureka` i ustaw adres serwera w konfiguracji aplikacji.

```yaml
spring:
  application:
    name: orders
  profiles:
    active: eureka
ravcube:
  eureka:
    default-zones: http://localhost:8761/eureka/
```

Klient OpenFeign może odwołać się do zarejestrowanej usługi po nazwie.
