# Dziennik bazy wiedzy

## [2026-12-18] Cache | Kolizje transakcji Redis

Poprawiono wynik `replace` po odrzuceniu transakcji `WATCH`/`EXEC`.
[Test integracyjny](../../lib/cache/core/src/test/java/com/ravcube/jcube/lib/cache/RedisCacheStoreTest.java)
odtwarza równoczesny zapis i sprawdza zwrócenie `false`.

## [2026-12-17] CI | Ponawianie publikacji Maven

[Workflow wydania](../../.github/workflows/release.yml) ponawia publikację po
timeoutach GitHub Packages i pozwala wskazać istniejący tag ręcznie.

## [2026-12-17] CI | Wydania z gałęzi release

Push do `release/*` tworzy tag, publikuje biblioteki Maven i prerelease.
Merge PR do `master` promuje istniejące wydanie. Starsze wydania nie zastępują
nowszego stabilnego GitHub Release jako `latest`.

## [2026-12-17] Gradle | Domyślny Spring Boot 4.2.0

Zmieniono domyślne wersje Boot i Cloud na 4.2.0 i 2026.0.0. Wybór integracji
Blaze uwzględnia teraz także domyślną wersję z katalogu. CI nadal sprawdza
Boot 3.5.6. [Przewodnik Data](../../docs/libraries/data/views.md) opisuje
dobór integracji Hibernate dla klienta Boot 3.5.

## [2026-12-17] Dokumentacja | Strona startowa README

Rozbudowano [README](../../README.md) o nawigację do GitHub Pages, szybki start,
katalog bibliotek, komendy lokalne i licencję.

## [2026-12-17] CI | Zależności konsumenta Maven

Uzupełniono [POM konsumenta](../../verification/maven-consumer/pom.xml) o
Search i Security. Lokalna publikacja oraz `clean compile` konsumenta
Maven przeszły dla Spring Boot 3.5.6.

## [2026-12-17] Dokumentacja | Maven Central i dostęp do pakietów

Zaktualizowano [instalację](../../docs/getting-started/index.md) o konfigurację
Maven Central bez tokena. Zachowano instrukcję GitHub Packages dla wydań
publikowanych przez obecny workflow.

## [2026-12-17] Dokumentacja | Komunikacja Event

Dodano [przewodnik komunikacji Event](../../docs/libraries/event/communication.md)
z przepływem lokalnym, Outbox, Debezium, Kafka i obsługą rollback.

## [2026-12-17] Dokumentacja | Metoda RefreshNotifier.publish

Wyeksponowano metodę instancji w [przewodniku Stream](../../docs/libraries/stream.md)
i ujednolicono przykład wywołania w serwisie aplikacji.

## [2026-12-17] Dokumentacja | Odświeżenie Stream przez Pub/Sub

Dodano [przykład zgłaszania odświeżenia](../../docs/libraries/stream/refresh.md)
oraz opis przepływu od transakcji przez Redis do klienta SSE.

## [2026-12-17] Dokumentacja | Przewodniki klientów i publikacja testów

Uporządkowano [dokumentację](../../docs/index.md) według bibliotek i tematów. Dodano konfiguracje API Cache, Search i Security. Moduły testowe są publikowane w GitHub Packages i objęte BOM.

## [2026-12-17] Moduły | Usunięcie lib:common

Usunięto ogólny moduł `lib:common` i nieużywany `UniqueIndex`.
`event:core` nie potrzebował tej zależności. Weryfikacja struktury i `check`
przeszły. Katalog bibliotek opisuje pozostałe moduły `common` wewnątrz rodzin.

## [2026-12-17] CI | Rozwiązywanie wtyczek Gradle

Podany przebieg zatrzymał się na HTTP 429 podczas pobierania BOM wtyczki
Kotlin. [Konfiguracja wtyczek](../../settings.gradle.kts) w GitHub Actions
korzysta najpierw z lustra Maven Central. Gradle uruchomiony z pustym cache
przeszedł etap konfiguracji.

## [2026-12-17] Spring | Zgodność z Boot 4

Dostosowano konfigurację kontenerów, Outbox, Stream i integrację Blaze do
Boot 4. Idempotency4j 0.2 używa dzierżaw zapisywanych w cache. Pełne `check`
przeszło dla Boot 3.5.6, 4.1.3 i 4.2.0. CI korzysta z lustra Maven Central.
Integracja Hibernate w opublikowanej bibliotece
wymaga wyboru odpowiedniej wersji po stronie klienta Boot 4, jak opisano w
[zgodności ze Springiem](concepts/spring-compatibility.md).

## [2026-12-16] CI | Macierz Spring Boot 4

Zastąpiono próby Boot 3.4.0 i 3.4.12 wydaniami 4.1.3 i 4.2.0 z odpowiadającymi
wersjami Cloud. Lokalne `testClasses` dla obu nowych par zatrzymało się na
kompilacji. Migracja kodu do Spring Boot 4 pozostaje do wykonania.

## [2026-12-16] CI | Wyrównanie wersji Testcontainers

Wykryto, że BOM Spring Boot wymuszał rdzeń Testcontainers 1.21.3 przy modułach
2.0.5. Główna konfiguracja wymusza teraz BOM 2.0.5. CI sprawdza dostępność
Dockera, a domyślny cache konfiguracji Gradle jest wyłączony ze względu na
kontrolę struktury projektów. Pełne `check` przeszło lokalnie.

## [2026-12-16] Data | Podział na API, core i common

Kontrakt encji trafił do `data:common`, fabryka Blaze i wykonanie zapytań do
`data:core`, a repozytorium, serwis bazowy i konfiguracja Spring do
`data:api`. Testy PostgreSQL przeniesiono do API. Outbox korzysta z nowej
fasady. Pełne `check` przeszło z jednym workerem po ponowieniu testów
kontenerowych. Lokalna publikacja i kompilacja klientów Gradle oraz Maven
również przeszły.

## [2026-12-16] Gradle | Podział konfiguracji bibliotek

Wydzielono kontrolę struktury i publikację Maven z `lib/build.gradle.kts`.
Lokalna publikacja wszystkich bibliotek, kontrola struktury i klient Gradle
z opublikowanym BOM zakończyły się powodzeniem.

## [2026-12-16] dokumentacja | Przewodniki klientów JCube

Publiczne strony zawierają polskie instrukcje instalacji i pierwszego użycia.
Szczegóły Event, Stream, konfiguracji bibliotek i testów znajdują się w wiki.
Pages korzysta ze ścieżki bazowej repozytorium, a konfiguracja publikacji Maven
odczytuje nazwę repozytorium z GitHub Actions.

## [2026-12-16] pages | Dokumentacja pod ścieżką jcube

Workflow Pages przygotowuje witrynę pod `jcube/` i przekierowanie z katalogu
głównego, gdy nazwa repozytorium jest inna. Dla repozytorium `jcube` publikuje
witrynę bez dodatkowego podkatalogu.

## [2026-12-16] pakiety | Zmieniono przestrzeń nazw na com.ravcube.jcube

Przeniesiono źródła Java i Kotlin oraz zaktualizowano importy, rejestrację
Springa, konfigurację Kafka, grupy Maven i dokumentację. Pełne zadanie
`check` oraz kompilacja testów zakończyły się powodzeniem.

## [2026-12-16] Gradle | BOM JCube i testy zgodności Spring

Uproszczono konfigurację Gradle i katalog wersji. Dodano publikowany BOM JCube,
testy klientów Gradle i Maven oraz macierz Spring Boot/Cloud i ręczny workflow
zgodności. Pełne testy przeszły lokalnie dla Boot 3.4.0, 3.4.12 i 3.5.6.
Szczegóły i ograniczenia zakresu opisuje
[strona zgodności](concepts/spring-compatibility.md).

## [2026-12-16] wydania | Publikacja Maven z tagów

Workflow wydania publikuje moduły bibliotek do GitHub Packages. Lokalna
publikacja wersji 1.2.3 utworzyła 30 POM-ów z wersjami zależności i poprawnymi
odwołaniami do modułów. Sprawdzono plan publikacji GitHub Packages bez wysyłki.
Dokumentacja zbudowała się w etapie Podman `docs-build`. Zadanie `doc-build`
nie może wyeksportować plików przez zdalny Podman z opcją `--output`.

## [2026-12-16] ci | Podsumowanie testów w GitHub Actions

CI zapisuje wynik Gradle i liczby testów z raportów JUnit XML w podsumowaniu
przebiegu. Brak raportów jest sygnalizowany osobno.

## [2026-12-16] ci | Ponawianie błędów serwera zależności

Po odpowiedzi Maven Central 429 workflow CI i wydania ponawiają Gradle
z ograniczonym opóźnieniem. Sprawdzono ponowienie na symulowanej odpowiedzi 429.

## [2026-12-16] ci | Dodano GitHub Actions

CI sprawdza PR-y. Merge do develop lub master tworzy tag, z którego budowane są
JAR-y publikowane w GitHub Release. Zmiany dokumentacji na master uruchamiają
publikację Docusaurus na GitHub Pages.

Lokalnie zweryfikowano `CI=true gradle check`, build wersji, tagowanie,
pakowanie JAR-ów oraz kompilację strony z docelową ścieżką Pages.

## [2026-12-15] funkcja | Outbox rejestruje Debezium Connector

Konfiguracja outboxa rejestruje lub aktualizuje connector przez Kafka Connect
po starcie Spring Boot. Testy commit i rollback korzystają z tej samej rejestracji
i odbierają zdarzenia z Kafki.

## [2026-12-15] testy | Sprawdzono outbox przez Debezium i Kafka

`OutboxKafkaCommitPublisherTest` i `OutboxKafkaRollbackPublisherTest` uruchamiają
PostgreSQL, Kafka i Kafka Connect z Debezium. Testy odbierają wiadomości z topiców
commit i rollback, sprawdzają klucz, payload i nagłówki, a także recovery.
Oba zestawy przeszły: 12 testów bez błędów. Kontrola struktury bibliotek i pełne
`gradle check` również zakończyły się powodzeniem.

## [2026-12-14] testy | Pokryto Stream przez Redis Testcontainers

Dodano testy kontraktu SSE, walidacji i limitów połączeń, routingu per zasób,
transakcyjnego AFTER_COMMIT, rozłączenia klienta oraz broadcastu między dwiema
instancjami Spring. Testy API używają RestAssured do asercji kodów HTTP, a Redis
startuje przez `test:redis` i Testcontainers. Konfiguracja Gradle ustawia adres
VM Podmana dla portów kontenerów na Windowsie. Przy lokalnym uruchomieniu Ryuk
był niedostępny, więc weryfikację wykonano z jego wyłączeniem wyłącznie w
procesie testowym; wspólny moduł zatrzymał Redis przy zamykaniu JVM. Testy
potwierdziły też jawne wiązanie konstruktora `StreamRegistry`,
nazwy parametrów ścieżki kontrolera i początkowy komentarz SSE wymuszający wysłanie
nagłówków od razu po subskrypcji.

## [2026-12-13] setup | Utworzono schemat wiki projektu

- Dodano reguły obsługi źródeł, indeks i stronę orientacyjną.
- Oryginalne źródła należy dodawać do `knowledge/sources/inbox/`.

## [2026-12-13] ingest | Zaimportowano wzorzec osobistej bazy wiedzy LLM

- Zachowano oryginalny tekst w `knowledge/sources/inbox/`.
- Dodano notatkę źródłową, syntezę, pojęcia, pytania projektowe i linki w indeksie.
- Ustawiono temat bazy zgodnie ze źródłem; zastąpiono początkową stronę
  orientacyjną stronami dotyczącymi wzorca LLM.

## [2026-12-13] synthesis | Dodano wiedzę o repozytorium

- Zebrano strukturę modułów z `settings.gradle.kts`, przewodników i zasad w
  `AGENTS.md`.
- Dodano syntezę architektury, katalog modułów, testowania, procesu pracy oraz
  granicy Event/Stream.
- Zauważono brak modułów Logger w tabeli mapy projektu i w grupach strony
  głównej dokumentacji; przewodnik Logger i Gradle je zawierają.

## [2026-12-13] maintenance | Skrócono i spolszczono główny AGENTS.md

- Szczegółowe reguły inżynieryjne przeniesiono do
  `knowledge/wiki/concepts/repository-engineering-rules.md`.
- Główny `AGENTS.md` wskazuje obowiązkową lekturę zasad przed zmianami kodu lub
  testów.

## [2026-12-13] architecture | Wydzielono neutralne kontrakty Cache i Logger

- Dodano moduły `cache:common` i `logger:common`; moduły `core` implementują i
  eksportują warstwy kontraktów.
- Zależności Event, Stream i Idempotency wskazują neutralny kontrakt Logger lub
  Cache bez zależności implementacyjnej.
- Kontrakty Search przeniesiono z `core` do `api`; implementacja repozytorium i
  konfiguracja pozostają w `core`, które eksportuje API.
- Usunięto produkcyjne zależności `api -> core`; konfiguracje Event/Stream i
  SecurityContext należą teraz do modułów `core`.
- Kontrakty Event (routing SPI) przeniesiono do `event:api`; `stream:core` ma
  własny publisher Kafka bez zależności od `event:core`.
- Walidator struktury sprawdza kierunek `core -> api/common` i blokuje
  produkcyjne zależności `api -> core`; nie udało się go uruchomić, bo wrapper
  Gradle nie może pobrać dystrybucji w środowisku bez sieci.
- Zaktualizowano przewodniki, mapę modułów i zasady Logger.
- `:lib:verifyLibraryStructure` nie uruchomił się: wrapper Gradle wymaga
  pobrania Gradle 8.13, a środowisko nie ma dostępu do `services.gradle.org`.

## [2026-12-13] zmiana | Stream używa Redis Pub/Sub do refreshy SSE

Zastąpiono transport refreshy Stream z Kafka na Redis Pub/Sub. Zaktualizowano
kontrakt publikacji, adapter, profile testowe i dokumentację Stream. Szczegóły:
[granica Stream, Redis i SSE](concepts/stream-event-boundary.md).

## [2026-12-15] testy | Standardowe profile dla outboxa

Testy commit i rollback aktywują profile aplikacji oraz profile testowe Kafka
i PostgreSQL. Usunięto wspólny plik pomocniczy publisherów. Profile uruchamiają
broker i bazę we wspólnej sieci, aplikacja testowa uruchamia Connect, a outbox
rejestruje connector.

## [2026-12-13] zmiana | Pub/Sub wydzielony do osobnej rodziny bibliotek

Dodano pubsub:common, pubsub:api i pubsub:core; Stream używa publicznego
kontraktu zamiast bezpośrednio korzystać z Redis. Dodano przewodnik Pub/Sub.

## [2026-12-13] refaktor | Uproszczono modele Search i kontrakty Event

Model zapytań Search i neutralne typy stronicowania są teraz w Kotlinowym
`search:common`; adapter Elasticsearch pozostał w `search:core`. Kontrakty
routingu Event przeniesiono do `event:common`, a wykrywanie typu zdarzenia jest
jawne w kontrakcie i realizowane przez bazowe adaptery w core. Gradle nie był
dostępny do weryfikacji: wrapper nie mógł uzyskać dostępu do blokady dystrybucji
Gradle 8.13 w katalogu użytkownika.

## [2026-12-13] refaktor | Uproszczono obsługę SSE w Stream

Zastąpiono indeks, stan kolejki per subskrypcja i dodatkowe mechanizmy heartbeat
jedną mapą lokalnych subskrypcji oraz prostym wysyłaniem do dopasowanych
emiterów. Zostawiono limity ID i liczby połączeń oraz broadcast Redis Pub/Sub
po commicie. Usunięto metryki, limity per klient, retry publikacji i kod
heartbeat. Walidacja subskrypcji jest w domenie Kotlin; adapter Pub/Sub
obsługuje wspólny kanał w obu kierunkach, model refreshu jest Kotlinowy, a DTO
SSE jest zagnieżdżone w registry. Adaptery i konfigurację umieszczono w
pakietach tematycznych `pubsub`, `sse` i `config`, bez dodatkowego katalogu
`infrastructure`.

## [2026-12-13] refaktor | Usunięto pustą warstwę aplikacyjną Stream

Usunięto `ClientStreamService`, który jedynie przekazywał wywołania. Kontroler
i adapter Pub/Sub delegują bezpośrednio do registry; nie ma już katalogu
`application` bez logiki orkiestracji. Spłaszczono też `infrastructure` do
pakietów `config`, `pubsub` i `sse`.

## [2026-12-13] refaktor | Uproszczono nazwy w Stream

Usunięto prefiks `Client` z typów Stream, m.in. `RefreshNotifier`,
`RefreshMessage`, `StreamRegistry` i `StreamController`. Zaktualizowano
konfigurację, testy i dokumentację.

## [2026-12-13] refaktor | Uproszczono współbieżność StreamRegistry

Zastąpiono globalny monitor `ConcurrentHashMap` i `Semaphore`, który atomowo
pilnuje limitu połączeń. Routing wysyła dopasowane powiadomienia bez tworzenia
tymczasowej listy emiterów; wysyłka korzysta z synchronizacji Springa.

## [2026-12-14] testy | Ujednolicono testy HTTP Idempotency i Security

Testy HTTP Idempotency i Security korzystają teraz z RestAssured wobec uruchomionych aplikacji. Usunięto testowe klienty Feign/Eureka z tych scenariuszy API; testy strumienia SSE i właściwe testy Feign zachowują swoje transporty.

## [2026-12-14] weryfikacja | Uruchomiono pełny zestaw testów bibliotek

gradle test zakończył się pomyślnie: 132 testy w 32 raportowanych zestawach, bez błędów i niepowodzeń. :lib:verifyLibraryStructure potwierdził 37 modułów i 7 rodzin api/common/core. Pełna kompilacja ujawniła brak zależności testowej Search API i OpenFeign w testach Eureki, brak zależności produkcyjnej OpenFeign w Security Core, błąd składni w teście Data, utracony format sufiksów tematów Event oraz brakujące pola w scalonym teście SSE; zostały poprawione.
## [2026-12-14] architektura | Dodano PostgreSQL outbox dla Event

Dodano rodzinę `lib:outbox:common/api/core`; jej publisherzy API są umieszczeni
w `lib:event:api` i rejestrowani przez `EventPublisher`. Commitowe zdarzenia zapisują się w transakcji biznesowej,
rollbackowe mają trwałe próby i recovery. Wysyłkę przejął Debezium Outbox Event
Router zamiast własnego pollera Kafka. Stare bezpośrednie publishery pozostają
w `event:core` jako deprecated. `lib:outbox:api` dostarcza konfigurację, a
`core` writer PostgreSQL i recovery. Kompilacja `event:api`, obu modułów outbox
oraz `:lib:verifyLibraryStructure --rerun-tasks` zakończyła się powodzeniem.

## [2026-12-14] architektura | Rozdzielono publiczne i abstrakcyjne klasy Event

Abstrakcyjne bazy publisherów, w tym outbox, są w `event:core`; klasy `Default...`
używane przez aplikacje oraz domyślne listenery są w `event:api`. Testy integracyjne
pozostają w API, a testy registry w core są jednostkowe. Kompilacja źródeł i testów
API, testów core oraz `:lib:verifyLibraryStructure` zakończyła się powodzeniem.

## [2026-12-14] refaktor | Zastąpiono SQL outboxa encjami JPA

Outbox korzysta teraz z encji `OutboxEventEntity` i `OutboxAttemptEntity` oraz
repozytoriów opartych o `lib:data`. Usunięto ręczną migrację i zapis przez
`JdbcTemplate`; blokowanie prób i ich recovery używa transakcji JPA. Dokumentacja
opisuje wymagane skanowanie encji i zarządzanie schematem JPA.

## [2026-12-14] funkcja | Konfigurowalne tabele outboxa

Dodano ustawienia schematu oraz nazw tabel zdarzeń i prób. Hibernate mapuje je
przez fizyczną strategię nazewnictwa ograniczoną do encji outboxa. Udokumentowano,
że blokady prób są blokadami wierszy PostgreSQL współdzielonymi między procesami;
zwykły odczyt i Debezium ich nie zakładają.

## [2026-12-14] testy | Zweryfikowano transakcje Event i outbox

7 testów bezpośredniej ścieżki Kafka oraz 12 testów publisherów outboxa w Event API
przeszło na Testcontainers. Outbox sprawdzono na PostgreSQL pod kątem commitów,
rollbacku batcha, osieroconej próby po awarii procesu, recovery bez duplikatów,
blokady współdzielonej w PostgreSQL, braku wysyłki bez publishera i zachowania
prób do audytu. Test nie uruchamia Kafka Connect; weryfikuje zapis w schemacie
Debezium Outbox Event Router. `:lib:verifyLibraryStructure` również przeszedł.

## [2026-12-17] poprawka | Stabilizacja diagramów Mermaid

Przypięto Mermaid 11.4.1 i dodano ładowanie przejść D3. Build kontenerowy oraz
test renderowania diagramów Event i Stream w Chrome zakończyły się powodzeniem.
Pages uruchamia test przeglądarkowy przed publikacją.

## [2026-12-17] poprawka | Prefiks serwera testowego Pages

Serwer testowy otrzymuje prefiks użyty podczas budowania. Build z `/jcube/`
oraz test czterech diagramów w Chrome przeszły lokalnie.

## [2026-12-17] konfiguracja | Publikacja wydań w Maven Central

Dodano podpisywanie i publikację bibliotek oraz BOM z `master` po scaleniu
wydania `release/*`. Konfiguracja wymaga sekretów Central Portal i GPG w GitHub
Actions. Zaktualizowano przewodnik instalacji i opis procesu wydawania.

## [2026-12-18] poprawka | Składnia i czytelność workflow wydania

Poprawiono wcięcie nagłówka `release.yml`, które powodowało błąd parsowania YAML.
Długie polecenia rozpoznawania, publikacji i promocji wydania przeniesiono do
skryptów. Testy skryptów wydania przeszły lokalnie.

## [2026-12-18] poprawka | Wznowienie publikacji po scaleniu

Dodano ręczne uruchomienie `tag.yml` na `master` dla istniejącego, scalonego
tagu oraz test nagłówków workflow i rozpoznawania tagów. Osiem testów przeszło.

## [2026-12-18] uproszczenie | Jeden workflow wydania

Po scaleniu `release/*` do `master` jeden workflow tworzy tag, publikuje
GitHub Release i GitHub Packages, a następnie Maven Central. Usunięto osobny
workflow tagowania i promocję prerelease. Zachowano ręczne wznowienie z tagu.

## [2026-12-18] konfiguracja | Pages w workflow wydania

Przeniesiono budowanie, test Mermaid i publikację GitHub Pages do `release.yml`.
Dokumentacja jest publikowana przy każdym pushu do `master`.

## [2026-12-18] wydajność | Równoległy Gradle i wspólna kompilacja wydania

Włączono dwa workery i cache builda w CI oraz wydaniu. Publikacje GitHub
i Central wykorzystują ten sam checkout. Docusaurus korzysta z cache npm.

## [2026-12-18] konfiguracja | Limity workerów CI i wydania

Ustawiono 4 workery dla testów CI i zgodności Spring oraz 8 dla publikacji
GitHub Packages i Maven Central.

## [2026-12-18] konfiguracja | Tagi na gałęziach wydania

Tag i GitHub Release powstają po pushu na `release/*`. Publikację Maven Central
uruchamia ręcznie operator, podając istniejący tag.

## [2026-12-18] wydanie | Ponowne użycie artefaktów Maven

Wydanie zapisuje repozytorium Maven jako artefakt Actions. Ręczna publikacja
sprawdza commit przebiegu, podpisuje gotowe pliki i wysyła je do Central Portal.

## [2026-12-18] testy | Równoległe klasy JUnit

Włączono równoległe klasy z limitem dwóch wątków. Współdzielone dane testów
otrzymały blokady, a test HTTP idempotencji korzysta z losowego portu.
