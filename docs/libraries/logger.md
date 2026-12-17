# Logger

Udostępnia neutralny interfejs logowania z domyślną implementacją Spring.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.logger:api")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.logger</groupId>
  <artifactId>api</artifactId>
</dependency>
~~~

</details>

## Konfiguracja

~~~java
import com.ravcube.jcube.lib.logger.LoggerConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(LoggerConfiguration.class)
class LoggingConfiguration {}
~~~

## Użycie

Wstrzyknij `LoggerFactory` i utwórz logger dla klasy.

~~~java
var logger = loggerFactory.getLogger(OrderService.class);
logger.info("Zapisano zamówienie {}", orderId);
~~~

Poziomy logowania ustaw w konfiguracji Spring Boot. Nie przekazuj tokenów ani danych wrażliwych do logów.

## Przykład serwisu

~~~java
import com.ravcube.jcube.lib.logger.Logger;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
class OrderService {
    private final Logger logger;

    OrderService(LoggerFactory factory) {
        this.logger = factory.getLogger(OrderService.class);
    }

    void confirm(String id) {
        logger.info("Potwierdzono zamówienie {}", id);
    }
}
~~~
