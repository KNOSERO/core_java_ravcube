# Moduły testowe

Moduły JCube Test uruchamiają usługi w Testcontainers i przekazują adresy do Spring Boot. Są publikowane wraz z bibliotekami produkcyjnymi. Dostęp do repozytorium opisuje [instalacja JCube](../getting-started/index.md).

Do testów Spring Boot dodaj także §spring-boot-starter-test§ w zakresie testowym. Wersję startera ustala BOM Spring Boot aplikacji.

## Instalacja

Skonfiguruj repozytorium i BOM jak w [instalacji JCube](../getting-started/index.md). Dodaj potrzebny moduł tylko do testów.

~~~kotlin
dependencies {
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    testImplementation("com.ravcube.jcube.test:redis")
}
~~~

W Maven dodaj zależność ze zakresem `test`.

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>redis</artifactId>
  <scope>test</scope>
</dependency>
~~~

## Profile testowe

Aktywuj profil biblioteki i odpowiadający mu profil testowy w `@ActiveProfiles`. Profil testowy uruchamia kontener i dostarcza adres połączenia. Bez niego aplikacja może połączyć się z adresem skonfigurowanym lokalnie.

Testy wymagają działającego Dockera lub zgodnego środowiska. Kontenery pobierają obrazy przy pierwszym uruchomieniu.

## Wybierz usługę

- [Redis](redis.md)
- [Kafka](kafka.md)
- [PostgreSQL](postgresql.md)
- [Elasticsearch](elasticsearch.md)
- [Keycloak](keycloak.md)
- [Eureka](eureka.md)
- [Oczekiwanie na warunek](awaitility.md)
- [Wspólna infrastruktura](common.md)
