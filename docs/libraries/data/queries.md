# Zapytania i serwis

`GenericService` łączy repozytorium z predykatami QueryDSL. Wygeneruj klasy Q dla encji w swoim projekcie.

~~~java
import com.ravcube.jcube.lib.data.service.GenericService;
import org.springframework.stereotype.Service;

@Service
class OrderService extends GenericService<Order, QOrder, Long> {
    void markPaid(Long id) {
        findOne(order -> order.id.eq(id)).ifPresent(order -> order.setPaid(true));
    }
}
~~~

Encja `Order` implementuje `EntityClass<Long>`. Serwis dziedziczy też `findAll`, `findPage`, `count`, `exists`, `create` i `delete`. Zmiany encji wykonuj w transakcji aplikacji.

~~~java
var orders = orderService.findAll(order -> order.paid.isTrue());
~~~
