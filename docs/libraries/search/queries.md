# Predykaty wyszukiwania

`SearchService` przyjmuje funkcję budującą predykat. Rozszerz serwis i przekaż repozytorium w konstruktorze.

~~~java
import com.ravcube.jcube.lib.search.service.SearchService;
import org.springframework.stereotype.Service;

@Service
class OrderSearchService extends SearchService<OrderDocument, String> {
    OrderSearchService(OrderSearchRepository repository) {
        super(repository);
    }
}
~~~

~~~java
var orders = service.findAll(q ->
    q.term("status", "ACTIVE").must(q.gte("total", 100.0)));
~~~

`term` dopasowuje dokładną wartość, `match` wyszukuje tekst, a `gte` i `lte` ograniczają zakres. Predykaty łącz przez `must`, `should` i `mustNot`. Nazwy pól muszą odpowiadać mapowaniu indeksu Elasticsearch.

Dla wyników stronicowanych użyj `findPage` z `Pageable`.
