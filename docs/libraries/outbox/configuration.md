# Konfiguracja Debezium i tabel

Outbox korzysta z PostgreSQL z włączonym `wal_level=logical`. Użytkownik replikacji potrzebuje uprawnień do odczytu tabeli i replikacji. Kafka Connect musi mieć zainstalowany konektor PostgreSQL Debezium.

~~~yaml
ravcube:
  data:
    base-packages: com.example.orders
  event:
    outbox:
      schema: public
      event-table: orders_outbox
      attempt-table: orders_outbox_attempt
      trusted-event-packages: com.example.orders.events
      recovery-stale-after-seconds: 120
      connect:
        url: http://localhost:8083
        name: orders-outbox
        database-host: postgres
        database-port: 5432
        database-name: orders
        database-user: ${OUTBOX_DATABASE_USER}
        database-password: ${OUTBOX_DATABASE_PASSWORD}
~~~

`database-host` musi być osiągalny z kontenera Kafka Connect. Adres `connect.url` musi być osiągalny z aplikacji. Opcjonalne `connect.username` i `connect.password` służą do uwierzytelnienia w Kafka Connect.

Konfiguracja encji dostarcza mapowanie tabel. Zapewnij tabele i schemat w bazie przed uruchomieniem produkcji. Nie używaj `ddl-auto=create-drop` na produkcji.

Dla rollback zarejestruj publisher rozszerzający `DefaultKafkaOutboxRollbackPublisher`. Mechanizm odzyskiwania sprawdza niedokończone próby po upływie ustawionego czasu.
