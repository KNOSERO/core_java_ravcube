# Security

Integruje aplikację Spring z Keycloak i zabezpiecza żądania tokenem JWT.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.security:api")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.security</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.security.config.SecurityApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(SecurityApiConfiguration.class)
class SecurityConfiguration {}
~~~

Włącz profil `keycloak` i podaj adres realm oraz identyfikator klienta.

~~~yaml
spring:
  profiles:
    active: keycloak
ravcube:
  keycloak:
    issuer-uri: https://identity.example.com/realms/orders
    client-id: orders
~~~

## Dane użytkownika

~~~java
import com.ravcube.jcube.lib.security.SecurityContext;

var roles = SecurityContext.getRoles();
var claims = SecurityContext.getClaims();
~~~

Kontekst jest dostępny podczas obsługi uwierzytelnionego żądania. Domyślna ścieżka logowania to `/auth/login`.

## Logowanie i odświeżanie

Klient Keycloak musi mieć włączoną obsługę bezpośrednich grantów dla logowania hasłem. Wyślij żądanie POST z nazwą użytkownika i hasłem.

~~~http
POST /auth/login
Content-Type: application/json

{"username":"example","password":"<hasło>"}
~~~

Odpowiedź zawiera `accessToken` i `refreshToken`. Token dostępu przekaż w nagłówku `Authorization: Bearer <token>`. Do `POST /auth/refresh` oraz `POST /auth/logout` przekaż JSON z polem `refreshToken`.

Ścieżkę bazową zmienisz przez `ravcube.security.auth.path`. Zabezpiecz tokeny przed zapisem w logach.

## Testy integracyjne

- [Keycloak w testach](../test-modules/keycloak.md)
