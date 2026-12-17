# Subskrypcja SSE

Otwórz połączenie dla jednego zasobu przez `/streams/{resourceName}/{resourceId}` albo dla wielu identyfikatorów przez `/streams/{resourceName}?ids=1,2`.

~~~javascript
const stream = new EventSource("/streams/orders/42");
stream.addEventListener("refresh", async event => {
    const { resourceId } = JSON.parse(event.data);
    const response = await fetch("/orders/" + encodeURIComponent(resourceId));
    if (response.ok) renderOrder(await response.json());
});
// Po opuszczeniu widoku wywołaj stream.close()
~~~

Adres subskrypcji określa nazwę zasobu. Dane zdarzenia SSE zawierają identyfikator i wersję. Po ponownym połączeniu pobierz aktualny stan z API, ponieważ sygnał mógł zostać pominięty. Zabezpiecz endpoint zgodnie z uprawnieniami użytkownika w aplikacji.

[Zgłaszanie odświeżenia](refresh.md) pokazuje, jak aplikacja wysyła sygnał przez Pub/Sub do Stream.
