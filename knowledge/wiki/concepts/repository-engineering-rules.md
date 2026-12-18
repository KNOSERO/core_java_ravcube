---
type: policy
title: "Zasady rozwoju repozytorium"
updated: "2026-12-13"
tags: [engineering, policy, repository]
---

# Zasady rozwoju repozytorium

Ta strona zawiera szczegółowe reguły projektowe przeniesione z głównego
`AGENTS.md`. Główny plik pozostaje krótkim punktem wejścia i wymaga zapoznania
się z tą stroną przed zmianami kodu lub testów.

## Zasady ogólne

- Stosuj KISS: wybieraj proste, jawne rozwiązania.
- Usuwaj istotne duplikacje, ale nie twórz abstrakcji, zanim nie ustali się
  stabilny wzorzec.
- Stosuj SOLID, gdy poprawia to utrzymywalność, testowalność lub granice.
- Przed nową implementacją sprawdź istniejące moduły, adaptery, utilities i
  punkty rozszerzeń. Rozwijaj istniejące rozwiązanie, jeśli pasuje do nowego
  przypadku; nie refaktoryzuj niezwiązanego kodu.
- Utrzymuj małe, przewidywalne publiczne API. Preferuj kompozycję nad
  dziedziczeniem, chyba że dziedziczenie jest istniejącym punktem rozszerzeń.
- Zachowuj układ modułów i konwencje projektu.

## Domena i warstwy

Modeluj reguły biznesowe w domenie, a dopiero później adaptuj je do Spring,
persistence, HTTP, Kafka, Redis, Keycloak, Eureka lub SSE. Kontrolery i adaptery
mają tłumaczyć wejście i delegować; nie powinny przejmować polityk biznesowych.

- **Domena:** reguły, decyzje, polityki i obiekty wartości.
- **Aplikacja:** orkiestracja przypadków użycia.
- **Adapter:** integracja transportu lub infrastruktury.
- **Kontrakt biblioteki:** stabilne API używane przez moduły konsumenckie.

## Granice modułów

W rodzinie trójmodułowej:

- `common` zawiera publiczne kontrakty neutralne transportowo; nie zależy od
  własnego `core` ani `api` i nie zawiera implementacji Spring, Kafka, HTTP,
  persistence ani transportu.
- `api` jest publiczną fasadą kompozycyjną; zależy od własnego `common` przez
  `api(...)` i od własnego `core` przez `implementation(...)`.
- `core` zawiera implementację i adaptery; zależy od własnego `common` przez
  `implementation(...)`, nigdy od własnego `api` ani `core` innej biblioteki.

Kierunek zależności: `api -> core`, `api -> common`, `core -> common`.
Integracje między rodzinami używają `implementation(project(":lib:<rodzina>:api"))`.
Konsument dodaje moduł `api`, aby otrzymać fasadę i runtime implementacji. Biblioteki
jednomodułowe są właściwe, gdy podział tworzyłby puste warstwy. Istniejące
biblioteki dwumodułowe zachowują obecny kontrakt do dedykowanej migracji. Jeśli
dwa moduły mogą posiadać zmianę, wybierz ten bliższy stabilnemu kontraktowi.

### Obowiązkowy przebieg zmiany biblioteki

1. Zapisz krótko role `common`, `core` i `api` w rodzinie; zaznacz brakujące
   warstwy, gdy rodzina jest jedno- lub dwumodułowa.
2. Przed przeniesieniem typu publicznego wyszukaj importy produkcyjne i testowe.
3. Określ, czy typ jest kontraktem, implementacją, konfiguracją kompozycji czy
   publicznym punktem rozszerzeń.
4. Zmień zależności Gradle przed kodem produkcyjnym.
5. Dodaj lub zaktualizuj test granicy konsumenta przez moduł `api`, którego
   używa aplikacja. Moduł `api` zależy od własnego `core` przez `implementation`.
6. Uruchom `./gradlew :lib:verifyLibraryStructure` przed testami modułów.
   Zadanie jest też częścią `check` bibliotek.
7. Uruchom najwęższe testy, następnie pełny `check`; nie uznawaj zmiany za
   zakończoną, jeśli weryfikacja jest czerwona.

## Języki

- Kod domenowy domyślnie pisz w Kotlinie.
- Używaj Javy dla integracji Spring, adapterów frameworków niskiego poziomu,
  API o dużej potrzebie interoperacyjności lub zgodności z istniejącymi
  modułami Java.
- Wybór Javy dla nowego zachowania domenowego uzasadnij w zmianie lub
  dokumentacji.
- Kotlin: preferuj niezmienne dane, jawne typy na granicach i czytelną
  nullowalność. Java: preferuj małe klasy i wstrzykiwanie przez konstruktor.

## Testy

- Test jest kontraktem zachowania. Stosuj TDD: czerwony test, minimalna zmiana,
  uproszczenie rozwiązania.
- Sprawdzaj obserwowalne zachowanie przez publiczne granice; nie testuj
  prywatnych metod, pól, kolekcji ani przypadkowej liczby wywołań.
- Nazwy testów krótko opisują wynik, np. `invalidIdsReturnBadRequest`.
  Utrzymuj widoczne Arrange-Act-Assert albo Given-When-Then.
- Odbijaj strukturę pakietów produkcyjnych; stosuj warstwy `domain`,
  `application`, `web`, `event`, `integration` i `support` tylko gdy oznaczają
  rzeczywistą granicę.
- Testy `core` obejmują zachowanie domeny/aplikacji i należący do niego adapter.
  Testy `api` sprawdzają publiczne granice z prawdziwym Spring wiring.
- W testach API, infrastruktury, HTTP, SSE, eventów, messaging, persistence i
  cache nie używaj Mockito/mocków jako ustawienia domyślnego. Preferuj prawdziwe
  beany albo nazwane, deterministyczne fakes na stabilnym porcie aplikacji.
- Testy muszą działać równolegle między klasami. Używaj portów przydzielanych
  przez system i unikalnych identyfikatorów danych. Dla współdzielonego stanu,
  którego nie można odizolować, stosuj `@ResourceLock` z nazwą zasobu.
  Metody jednej klasy domyślnie wykonują się kolejno.
- Dla PostgreSQL, Redis, Kafka, Elasticsearch, Keycloak i Eureka używaj
  istniejących `test:*` oraz Testcontainers, gdy zachowanie zewnętrznej usługi
  ma znaczenie. Nie twórz atrap kontenerów.
- Dla asynchroniczności czekaj na warunek przez `test:awaitility`; nie używaj
  arbitralnych `Thread.sleep`.
- Wydziel konfigurację kontenerów, aplikacje testowe, klientów HTTP/SSE i
  współdzielone fakes do `support` lub modułów `test:*`.
- Przepływ Stream API sprawdzaj przez realny Spring, granicę transakcji,
  `test:redis`, listener Pub/Sub i SSE: HTTP → notifier → Redis → listener → klient.

## Dokumentacja

Publiczna dokumentacja znajduje się w `docs/` i jest publikowana przez
Docusaurus. Przewodniki bibliotek należą do `docs/libraries/`, modułów testowych
do `docs/test-modules/`, orientacja projektu do `docs/getting-started/`; zmiany
stron wymagają aktualizacji `docs-site/sidebars.js`.

Przewodniki opisują użycie i zachowanie widoczne dla konsumenta. Wewnętrzne
szczegóły konfiguracji, architektury i testów zapisuj w `knowledge/wiki/`.
Publiczne strony JCube pisz po polsku. Zaczynaj od instalacji i pokazuj krótki
przykład użycia w aplikacji. Dokumentuj wyłącznie zweryfikowane ścieżki Gradle, pakiety,
właściwości, endpointy, beany i nazwy zdarzeń. Diagramy architektury, cyklu
życia i zależności zapisuj jako Mermaid.

Zadania Gradle dokumentacji to `doc-build` i `doc-dev`; wymagają Docker lub
Podman. Build generuje wynik w `docs-site/build/`. Przy zmianie dokumentacji
wykonaj `./gradlew.bat doc-build`, jeśli dostępny jest runtime kontenerowy;
jeśli nie, podaj konkretną przyczynę.

## Spring i integracje

Konfiguracja Spring ma być jawna i skupiona. Preferuj wstrzykiwanie przez
konstruktor, unikaj ukrywania ważnego zachowania w szerokim component scanning.
Adapter tłumaczy dane frameworka i deleguje; domena nie powinna zależeć od
Springa, chyba że biblioteka jest wprost integracją Spring.

## Logowanie

Biblioteki reusable zależą od `lib:logger:common`; backend należy do
`lib:logger:core`, który eksportuje kontrakt Logger. Aplikacja dodaje `core`,
gdy potrzebuje domyślnego backendu. Nie importuj bezpośrednio SLF4J,
Logback ani Commons Logging do kodu domenowego, aplikacyjnego, Stream lub Event.
Loguj kontekst techniczny i błędy; nie loguj payloadów biznesowych, tokenów,
nagłówków autoryzacyjnych ani pełnych obiektów zdarzeń. Zmiana zachowania
operacyjnego logów wymaga aktualizacji odpowiedniej dokumentacji.

## Granica Stream/Event

- `stream:common` utrzymuje neutralny kontrakt refreshu i błędy integracji.
- `stream:core` odpowiada za subskrypcje, routing, limity, cleanup i
  serializację SSE oraz integrację z portem Pub/Sub.
- `pubsub:core` zawiera adapter Redis; Stream używa `pubsub:api`.
- `stream:api` jest fasadą konsumencką, która dołącza `stream:core`.
- Refresh między instancjami korzysta z Redis Pub/Sub; `CacheStore` pozostaje
  magazynem klucz-wartość, a Event osobnym mechanizmem zdarzeń.
- Refresh niesie nazwę zasobu, ID i wersję źródłową, bez payloadu biznesowego.
- Kanał Redis jest usługowy i wspólny dla wszystkich podów danej usługi.

## Źródła i powiązania

- [Katalog modułów](module-catalog.md)
- [Granice modułów](module-boundaries.md)
- [Strategia testów](testing-strategy.md)
- [Proces rozwoju](development-workflow.md)
- [Granica Event i Stream](stream-event-boundary.md)
- [Getting Started](../../../docs/getting-started/index.md)
- [Dokumentacja bibliotek](../../../docs/index.md)
