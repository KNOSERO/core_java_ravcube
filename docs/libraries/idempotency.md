# Idempotency

Zapobiega ponownemu wykonaniu żądania HTTP z tym samym kluczem. Bez `CacheStore` dane są przechowywane lokalnie. Dla wielu instancji dodaj [Cache](cache.md) z Redis.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.idempotency:core")
}
```

Wersję biblioteki ustala [BOM JCube](../getting-started/index.md).

## Użycie

```java
import io.github.josipmusa.idempotency.spring.web.Idempotent;

@Idempotent(ttl = "PT1H")
@PostMapping("/payments")
PaymentResponse create(@RequestBody PaymentRequest request) {
    return paymentService.create(request);
}
```

Klient wysyła nagłówek `Idempotency-Key` z unikalną wartością. Ponowienie z tym samym kluczem i treścią zwraca zapisaną odpowiedź.
