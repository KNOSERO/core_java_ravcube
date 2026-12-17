# Idempotency

Chroni operacje HTTP przed ponownym wykonaniem z tym samym kluczem.

## Instalacja

~~~kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.idempotency:core")
}
~~~

Wersję ustala [BOM JCube](../getting-started/index.md). W Maven użyj podanych współrzędnych jako `groupId` i `artifactId`.

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.lib.idempotency</groupId>
  <artifactId>core</artifactId>
</dependency>
~~~

</details>

## Użycie

Konfiguracja Spring Boot włącza obsługę adnotacji automatycznie.

~~~java
import io.github.josipmusa.idempotency.spring.web.Idempotent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Idempotent(ttl = "PT1H")
@PostMapping("/payments")
PaymentResponse create(@RequestBody PaymentRequest request) {
    return paymentService.create(request);
}
~~~

Klient przekazuje nagłówek `Idempotency-Key`. Ponowienie z tym samym kluczem i treścią może zwrócić zapisaną odpowiedź. Bez `CacheStore` dane są lokalne. Dla wielu instancji dodaj [Cache](cache.md) z Redisem.
