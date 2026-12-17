---
type: concept
title: "Trwała publikacja Event przez PostgreSQL outbox"
updated: "2026-12-15"
source_count: 1
tags: [event, Kafka, PostgreSQL, Debezium, outbox]
---

# Trwała publikacja Event przez PostgreSQL outbox

Opcjonalna, samodzielna rodzina `lib:outbox` udostępnia implementację writer’a,
a publiczni publisherzy `AbstractEventPublisher` znajdują się w `event:api`.
Aplikacja publikuje przez istniejący `EventPublisher`. Zdarzenia commitowe
zapisują się w outboxie w transakcji biznesowej. Kafka Connect z Debezium Outbox
Event Router SMT czyta zatwierdzone inserty z PostgreSQL WAL i publikuje je do
Kafka.

## Przebieg i gwarancje

- `EventPublisher` ignoruje typ, dla którego nie ma zarejestrowanego publishera;
  taki typ nie tworzy wpisu outbox.
- Publisher commitowy zapisuje wiadomość w tej samej transakcji co zmiana
  biznesowa. Rollback tej transakcji usuwa oba zapisy.
- Publisher rollbackowy utrwala osobną próbę przed końcem bieżącej transakcji.
  Commit zamyka próbę bez wysyłki; rollback tworzy w nowej transakcji wpis do
  outbox. Recovery obsługuje awarię procesu przed callbackiem rollbacku.
  Niezależna transakcja wymaga dodatkowego połączenia w puli.
- Wiele zdarzeń można przekazać przez `EventPublisher.publish(List)`; każdy
  zarejestrowany publisher decyduje o fazie dla swojego typu.
- Dostarczanie Kafka jest co najmniej raz. Konsument deduplikuje po nagłówku
  `id`; Connector może wznowić od zapisanego offsetu po awarii.

Debezium zmniejsza kod biblioteki, bo usuwa polling, leasing, retry i własne
wysyłanie przez `KafkaTemplate`. Wymaga jednak Kafka Connect, PostgreSQL logical
decoding, slotu replikacji i monitorowania zatrzymywanego przez slot WAL.
Outbox rejestruje konfigurację Connectora przez REST Kafka Connect po starcie
Spring Boot. Istniejącą zgodną konfigurację pozostawia bez zmian.

Tabela outbox i terminalne próby wymagają retencji operacyjnej. Stare wpisy
można usuwać po okresie retencji dopasowanym do przestoju Connectora i jego
offsetów.

## Integracja

Dodaj `implementation(project(":lib:outbox:api"))`, zaimportuj
`EventOutboxConfiguration` i skonfiguruj jawne
`ravcube.event.outbox.trusted-event-packages`. Encje JPA outboxa są skanowane
przez konfigurację biblioteki, a repozytoria używają `lib:data:api`. Skonfiguruj
`ravcube.event.outbox.schema`, `event-table` i `attempt-table`, jeśli chcesz
zmienić domyślne `public.ravcube_event_outbox` i
`public.ravcube_event_outbox_attempt`. Ustawienia nazw są identyfikatorami
PostgreSQL z małych liter, cyfr i `_`. Skonfiguruj zarządzanie schematem JPA dla
encji; repozytorium biznesowe i outbox muszą korzystać z tej samej bazy i
menedżera transakcji. Recovery domyślnie działa co 30 sekund i wybiera próby
starsze niż 120 sekund; kontrolują to `recovery-interval-ms` i
`recovery-stale-after-seconds`.

Ustaw `ravcube.event.outbox.connect.url`, `name`, `database-host`,
`database-name`, `database-user` i `database-password`. `database-port` domyślnie
wynosi 5432. Opcjonalne `username` i `password` służą do HTTP Basic w Kafka
Connect. Adres bazy musi być osiągalny z Connect. Nazwa connectora jest wspólna
dla replik obsługujących tę samą tabelę i unikalna w klastrze Connect. Z niej
powstają nazwy slotu i publikacji. Rejestracja ponawia nieudane próby w tle
co 30 sekund. Aplikacja może zapisywać zdarzenia podczas niedostępności Connect.
Stan zadania connectora wymaga monitorowania w Kafka Connect.

Blokada `PESSIMISTIC_WRITE` próby rollbacku jest blokadą wiersza PostgreSQL,
więc współdziała między mikroserwisami podłączonymi do tej samej bazy i tej
samej tabeli. Zwykły odczyt nie blokuje; Debezium czyta tabelę zdarzeń z WAL.
Mikroserwis współdzielący recovery musi ustawić te same `schema` i
`attempt-table`.

## Zweryfikowane scenariusze

Testy integracyjne Event API dla publisherów outboxa uruchamiają PostgreSQL,
Kafka i Kafka Connect z Debezium przez Testcontainers i sprawdzają
commit, rollback batcha razem ze zmianą biznesową, trwałą próbę rollbacku,
odzyskanie osieroconej próby, brak duplikatu przy kolejnym recovery oraz
pominięcie próby zablokowanej przez inną transakcję. Testy Event API nadal
sprawdzają bezpośrednią ścieżkę Kafka. Testy outboxa używają tego samego
`KafkaDomainEvent` i sprawdzają zgodność topiców `kafka.event.commit` oraz
`kafka.event.rollback` ze starą ścieżką, wiersz w formacie Debezium Outbox Event
Router oraz odbiór wiadomości z Kafki po przejściu przez connector. Asercje
obejmują klucz, payload i nagłówki typu oraz źródła. Testy przekazują adres Connect w konfiguracji, a connector rejestruje kod
outboxa. PostgreSQL i Kafka
startują przez standardowe profile `test-postgresql` i `test-kafka`, wraz z profilami
aplikacji `postgresql` i `kafka`. Aplikacja testowa uruchamia jedynie usługę Connect.

Nowe typy rejestrują się przez `DefaultKafkaOutboxCommitPublisher` albo
`DefaultKafkaOutboxRollbackPublisher` z `event:api`. Stare `DefaultKafkaPublisher` i
`DefaultKafkaRollbackPublisher` nadal działają, ale pozostają deprecated i
wysyłają bez trwałego zapisu.

## Źródła

- [Przewodnik Event](../../../docs/libraries/event.md)
- [Writer outbox](../../../lib/outbox/core/src/main/java/com/ravcube/jcube/lib/event/outbox/JpaEventOutboxWriter.java)
- [Rejestracja connectora](../../../lib/outbox/core/src/main/java/com/ravcube/jcube/lib/event/outbox/OutboxConnectorRegistrar.java)
- [Encje outbox](../../../lib/outbox/core/src/main/java/com/ravcube/jcube/lib/event/outbox/entity/OutboxEventEntity.java)
- [Publisher commitowy](../../../lib/event/api/src/main/java/com/ravcube/jcube/lib/event/outbox/DefaultKafkaOutboxCommitPublisher.java)
- [Publisher rollbackowy](../../../lib/event/api/src/main/java/com/ravcube/jcube/lib/event/outbox/DefaultKafkaOutboxRollbackPublisher.java)
- [Abstrakcyjna baza publishera](../../../lib/event/core/src/main/java/com/ravcube/jcube/lib/event/publisher/AbstractKafkaOutboxPublisher.java)
- [Debezium Outbox Event Router](https://debezium.io/documentation/reference/transformations/outbox-event-router.html)
- [Debezium PostgreSQL Connector](https://debezium.io/documentation/reference/stable/connectors/postgresql.html)
