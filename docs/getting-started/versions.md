# Wersje i profile Spring

## Wersje

BOM JCube zarządza wersjami artefaktów JCube. Domyślnym celem projektu jest Spring Boot 4.2.0. Wersję Spring Boot w aplikacji wybiera jej autor. Jeżeli używasz Spring Cloud, wybierz linię Cloud zgodną z wybraną wersją Boot.

CI sprawdza następujące pary.

| Spring Boot | Spring Cloud |
| --- | --- |
| 3.5.6 | 2025.0.1 |
| 4.1.3 | 2025.1.5 |
| 4.2.0 | 2026.0.0 |

Aktualną macierz znajdziesz w [workflow CI](https://github.com/KNOSERO/jcube/blob/master/.github/workflows/ci.yml). Domyślna publikacja Data korzysta z Hibernate 7.2. Dla Boot 3.5 zastosuj wariant Hibernate 6.2 zgodnie z [przewodnikiem Data](../libraries/data/views.md).

## Profile

Profil wybiera zachowanie biblioteki. Aktywuj go w aplikacji, w środowisku lub w teście.

~~~yaml
spring:
  application:
    name: orders
  profiles:
    active: redis,stream
ravcube:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
~~~

Alternatywnie ustaw `SPRING_PROFILES_ACTIVE=redis,stream`. Dla różnych środowisk używaj plików `application-dev.yml` i `application-prod.yml`. Hasła przekazuj przez zmienne środowiskowe lub magazyn sekretów.

Profile dostępne w JCube obejmują `redis`, `kafka`, `stream`, `elasticsearch`, `keycloak`, `eureka` i `fault-tolerance`. Niektóre wybierają implementację lub konfigurację połączenia, inne dostarczają ustawienia dla danego środowiska. Zawsze sprawdź przewodnik biblioteki.
