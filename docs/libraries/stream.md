# Stream

Wysyła do przeglądarki sygnał o zmianie zasobu przez SSE. Klient pobiera aktualne dane z API. Włącz profile `stream` i `redis` oraz dodaj zależność `com.ravcube.jcube.lib.logger:api` w tej samej wersji.

## Instalacja

```kotlin
dependencies {
    implementation("com.ravcube.jcube.lib.stream:api:1.2.3")
}
```

Wersję zastąp wersją opublikowanego wydania. Konfigurację repozytorium znajdziesz w [pierwszych krokach](../getting-started/index.md).

## Użycie

Zaimportuj `StreamApiConfiguration` i `LoggerConfiguration` przez `@Import` w konfiguracji Spring. W transakcji wywołaj wstrzyknięty `RefreshNotifier`.

```java
refreshNotifier.publish(new RefreshMessage("claims", claimId, version));
```

Klient otwiera subskrypcję i odświeża dane po sygnale.

```javascript
const stream = new EventSource("/streams/claims?ids=123");
stream.addEventListener("refresh", async event => {
    const { resourceId } = JSON.parse(event.data);
    const response = await fetch("/claims/" + resourceId);
    if (response.ok) renderClaim(await response.json());
});
```

Po ponownym połączeniu pobierz aktualny stan przez API.
