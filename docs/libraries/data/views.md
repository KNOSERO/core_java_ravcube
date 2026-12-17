# Widoki i wersja Hibernate

Blaze Entity Views pozwala pobrać projekcję encji. Umieść widoki w pakiecie wskazanym przez `ravcube.data.base-packages`. Konfiguracja [Data](../data.md) rejestruje widoki wraz z repozytoriami.

~~~java
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;

@EntityView(Order.class)
interface OrderView {
    @IdMapping Long getId();
    boolean getPaid();
}
~~~

Repozytorium udostępnia operacje `EntityViewExecutor`. Przykładowo:

~~~java
var views = orderRepository.findAll(predicate, OrderView.class);
~~~

## Spring Boot 3.5

Domyślna publikacja Data zawiera integrację Blaze dla Hibernate 7.2 i jest przeznaczona dla Boot 4. W aplikacji Boot 3.5 wyklucz `com.blazebit:blaze-persistence-integration-hibernate-7.2` ze wszystkich ścieżek i dodaj `com.blazebit:blaze-persistence-integration-hibernate-6.2` w wersji Blaze używanej przez wydanie JCube. Sprawdź wersję w [katalogu projektu](https://github.com/KNOSERO/jcube/blob/master/gradle/libs.versions.toml).

W Gradle wykluczenie może objąć konfiguracje aplikacji.

~~~kotlin
configurations.configureEach {
    exclude(group = "com.blazebit", module = "blaze-persistence-integration-hibernate-7.2")
}

dependencies {
    runtimeOnly("com.blazebit:blaze-persistence-integration-hibernate-6.2:1.6.20")
}
~~~

W Maven dodaj wykluczenie do każdej zależności wprowadzającej integrację 7.2 i dodaj zależność integracji 6.2 z właściwą wersją.
