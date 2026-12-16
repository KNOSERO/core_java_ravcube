# Security

Integruje Spring Security z Keycloak. Włącz profil `keycloak` i ustaw `ravcube.keycloak.issuer-uri` na adres realm oraz `ravcube.keycloak.client-id`.

Dodaj `@ComponentScan("com.ravcube.jcube.lib.security")` do konfiguracji Spring.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.security:api:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

W kodzie obsługującym żądanie odczytaj role lub atrybuty tokenu.

```java
import com.ravcube.jcube.lib.security.SecurityContext;

var roles = SecurityContext.getRoles();
var claims = SecurityContext.getClaims();
```

Domyślna konfiguracja udostępnia `/auth/login`, `/auth/refresh` i `/auth/logout`. Pozostałe żądania wymagają uwierzytelnienia.
