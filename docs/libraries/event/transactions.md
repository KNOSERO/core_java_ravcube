# Commit i rollback

Wstrzyknij `EventPublisher` i publikuj zdarzenia w transakcji. Router wybiera publisher zarejestrowany dla typu zdarzenia. Gdy nie ma publishera dla danego typu, zdarzenie jest pomijane.

## Obsługa po commit

Dla zdarzenia `OrderCreated` z [Event](../event.md) zarejestruj listener.

~~~java
import com.ravcube.jcube.lib.event.listener.DefaultCommitListener;
import org.springframework.stereotype.Component;

@Component
class OrderCreatedListener extends DefaultCommitListener<OrderCreated> {
    @Override public void on(OrderCreated event) {
        // Wykonaj obsługę po zatwierdzeniu
    }
}
~~~

## Obsługa po rollback

Utwórz osobny typ zdarzenia oraz publisher i listener. Dodaj je tylko wtedy, gdy potrzebujesz powiadomienia o wycofaniu.

~~~java
@Component
class OrderFailedPublisher extends DefaultRollbackPublisher<OrderFailed> {}

@Component
class OrderFailedListener extends DefaultRollbackListener<OrderFailed> {
    @Override public void on(OrderFailed event) {
        // Obsłuż wycofanie
    }
}
~~~

Publikację `OrderFailed` zarejestruj przez `EventPublisher` w transakcji. Obsługa nastąpi po rollback.
