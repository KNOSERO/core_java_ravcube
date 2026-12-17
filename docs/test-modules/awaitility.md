# Oczekiwanie na warunek

Moduł udostępnia `Eventually` do sprawdzania wyników operacji asynchronicznych.

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:awaitility")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>awaitility</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

~~~java
import com.ravcube.jcube.test.awaitility.Eventually;
import java.time.Duration;

Eventually.until(
    Duration.ofSeconds(10),
    Duration.ofMillis(100),
    () -> listener.hasReceived("order-1")
);
~~~

Pierwszy czas określa limit oczekiwania, drugi odstęp między sprawdzeniami. `untilAsserted` pozwala ponawiać asercje.
