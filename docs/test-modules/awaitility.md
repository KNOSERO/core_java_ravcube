# Oczekiwanie na warunek

Pozwala czekać na wynik operacji asynchronicznej bez ręcznego opóźniania testu.

## Użycie w repozytorium

```kotlin
dependencies {
    testImplementation(project(":test:awaitility"))
}
```

```java
Eventually.until(
        Duration.ofSeconds(10),
        Duration.ofMillis(100),
        () -> listener.hasReceived("policy-1")
);
```
