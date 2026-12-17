# Redis i profile

Włącz profil `redis`, aby wszystkie instancje korzystały z tego samego magazynu.

~~~yaml
spring:
  profiles:
    active: redis
ravcube:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    database: 0
    username: ${REDIS_USERNAME:}
    password: ${REDIS_PASSWORD:}
    timeout: 2s
~~~

Biblioteka przekłada te ustawienia na konfigurację Spring Data Redis. Wartości zapisywane w Redis muszą obsługiwać serializację Javy. Używaj zgodnych klas we wszystkich instancjach.

Bez profilu `redis` dane pozostają w pamięci konkretnego procesu.
