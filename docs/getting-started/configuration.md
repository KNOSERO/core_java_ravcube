# Konfiguracja aplikacji

Dodaj zależności z [instalacji](index.md). Następnie zaimportuj konfiguracje bibliotek, których używasz. Spring zarejestruje ich beany w kontekście aplikacji.

~~~java
import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import com.ravcube.jcube.lib.event.config.ConfigKafkaEventListeners;
import com.ravcube.jcube.lib.event.publisher.ConfigRoutingEventPublisher;
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({CacheApiConfiguration.class, ConfigRoutingEventPublisher.class, ConfigKafkaEventListeners.class,
        LoggerConfiguration.class})
class JcubeConfiguration {}
~~~

Powyższy przykład wymaga zależności Cache, Event i Logger. Każdy przewodnik pokazuje własne zależności i importy.

## Profile

Profil wybiera wariant integracji. Możesz aktywować kilka profili jednocześnie.

~~~yaml
spring:
  application:
    name: orders
  profiles:
    active: redis,kafka
  kafka:
    bootstrap-servers: ${KAFKA_SERVERS:localhost:9092}
ravcube:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
  kafka:
    consumer:
      group-id: orders
      trusted-packages: com.example.orders.events
~~~

W środowisku produkcyjnym możesz ustawić `SPRING_PROFILES_ACTIVE` i zmienne połączeń w konfiguracji wdrożenia. Spring wczytuje także pliki `application-{profil}.yml`.

## Wybór konfiguracji

| Biblioteka | Konfiguracja Spring | Profil |
| --- | --- | --- |
| [Data](../libraries/data.md) | `BlazeConfig` | bez wymaganego profilu |
| [Cache](../libraries/cache.md) | `CacheApiConfiguration` | `redis` dla Redis |
| [Event](../libraries/event.md) | `ConfigRoutingEventPublisher` | `kafka` dla Kafka |
| [Search](../libraries/search.md) | `SearchApiConfiguration` | `elasticsearch` |
| [Stream](../libraries/stream.md) | `StreamApiConfiguration`, `LoggerConfiguration` | `stream,redis` |
| [Logger](../libraries/logger.md) | `LoggerConfiguration` | bez wymaganego profilu |
| [Security](../libraries/security.md) | `SecurityApiConfiguration` | `keycloak` |

Idempotency korzysta z autokonfiguracji Spring Boot. Eureka i Odporność dostarczają ustawienia przez profile opisane w ich przewodnikach.

Adresy usług, dane dostępowe i pakiety repozytoriów należą do konfiguracji aplikacji. Hasła przechowuj w sekretach środowiska.
