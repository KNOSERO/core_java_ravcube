# Logger

## Wyjaśnienie

Biblioteka udostępnia jedną abstrakcję logowania, dzięki czemu moduły infrastrukturalne
nie zależą bezpośrednio od konkretnej biblioteki aplikacji.

Aplikacja korzysta z:

~~~text
moduł aplikacji
    -> logger:core
       -> logger:api
       -> logger:common (LoggerFactory / Logger)
    -> Spring Commons Logging
    -> backend logowania aplikacji
~~~

~~~mermaid
graph LR
    Consumer[Moduł aplikacji] --> LoggerCore[logger:core]
    Stream[stream:core] --> LoggerCommon[logger:common]
    Event[event:core] --> LoggerCommon
    LoggerCore --> LoggerApi[logger:api]
    LoggerCore --> LoggerCommon
    LoggerCore --> Spring[Spring logging facade]
    Spring --> Runtime[Logger runtime aplikacji]
~~~

## Instalacja

Dla własnej biblioteki:

~~~kotlin
dependencies {
    implementation(project(":lib:logger:common"))
}
~~~

W aplikacji Spring z gotową implementacją:

~~~kotlin
dependencies {
    implementation(project(":lib:logger:core"))
}
~~~

Event i Stream używają kontraktu z `logger:common`. Aplikacja dodaje
`logger:core`, gdy chce domyślną implementację Spring Commons Logging.

## Pierwsze użycie

~~~java
public final class ExampleComponent {
    private final Logger logger;

    public ExampleComponent(LoggerFactory loggerFactory) {
        this.logger = loggerFactory.getLogger(ExampleComponent.class);
    }

    public void run(String resourceName) {
        logger.info("Starting resource {}", resourceName);
    }
}
~~~

Logujemy przebieg, identyfikatory techniczne i błędy. Nie logujemy payloadów
biznesowych, tokenów, nagłówków autoryzacyjnych ani całych obiektów eventów.

## Własna implementacja

Aplikacja może dostarczyć własny bean LoggerFactory. Implementacja zachowuje
poziomy debug, info, warn i error. Domyślna implementacja używa Spring Commons
Logging, więc wybór backendu pozostaje po stronie aplikacji.

`Logger` i `LoggerFactory` z `logger:common` nie zawierają zależności od Springa.
