# Pub/Sub

## Zakres

`lib:pubsub` udostępnia kontrakt publikowania i obsługi wiadomości na kanałach
oraz adapter Redis Pub/Sub. Każda instancja aplikacji subskrybuje kanał
niezależnie, więc wiadomość trafia do wszystkich aktywnych subskrybentów. Moduł
nie przechowuje wiadomości ani ich nie odtwarza po reconnect.

## Moduły

| Moduł | Rola |
| --- | --- |
| `lib:pubsub:common` | Neutralne kontrakty `PubSubPublisher` i `PubSubMessageHandler`. |
| `lib:pubsub:api` | Fasada, która dołącza implementację Redis. |
| `lib:pubsub:core` | Publikacja i subskrypcja przez Spring Data Redis. |

## Instalacja

~~~kotlin
dependencies {
    implementation(project(":lib:pubsub:api"))
}
~~~

Aktywuj profil `redis`. Połączenie konfiguruje moduł przez `spring.data.redis.*`;
można ustawić bezpośrednio te właściwości albo użyć `ravcube.redis.host`,
`ravcube.redis.port`, `ravcube.redis.database`, `ravcube.redis.username`,
`ravcube.redis.password` i `ravcube.redis.timeout`. Cache i Pub/Sub mogą
współdzielić tę samą instancję Redis.

Import `PubSubApiConfiguration` włącza adapter Redis:

~~~java
@Import(PubSubApiConfiguration.class)
class MessagingConfiguration {
}
~~~

Jeśli używasz Stream, `StreamApiConfiguration` importuje tę konfigurację
automatycznie.

## Publikowanie

Wstrzyknij `PubSubPublisher` i wyślij tekst na nazwany kanał:

~~~java
long subscribersNotified = pubSubPublisher.publish("orders.changed", payload);
~~~

Wynikiem jest liczba aktywnych subskrybentów, które Redis powiadomił. Zero
oznacza, że w chwili publikacji nikt nie nasłuchiwał kanału.

## Odbieranie

Zarejestruj bean implementujący `PubSubMessageHandler`. Moduł automatycznie
subskrybuje kanał zwrócony przez `channel()` i przekazuje tekst do `onMessage`.
Wszystkie instancje subskrybujące ten sam kanał otrzymują tę samą wiadomość;
nie ma grupy konsumentów rozdzielającej wiadomości pomiędzy pody.

## Dostarczenie

Redis Pub/Sub dostarcza wiadomości tylko aktywnym subskrybentom. Nie jest
trwałym logiem ani kolejką. Stosuj go do sygnałów, dla których odbiorca może
odzyskać stan ze źródła prawdy, np. ponownie pobierając dane przez REST.
