# Profile i limity

Włącz `stream,redis`. Ustaw `spring.application.name` tak samo na wszystkich instancjach danej usługi. Nazwa wyznacza kanał Redis. Możesz ją też podać przez `ravcube.stream.pubsub.service-name`.

~~~yaml
spring:
  application:
    name: orders
  profiles:
    active: stream,redis
ravcube:
  stream:
    path: /streams
    timeout: 30m
    max-ids-per-subscription: 100
    max-subscriptions: 1000
~~~

Przekroczenie limitu subskrypcji skutkuje HTTP 429. Niepoprawna lista identyfikatorów skutkuje HTTP 400. Przykład ustawienia połączenia Redis znajdziesz w [zgłaszaniu odświeżenia](refresh.md).
