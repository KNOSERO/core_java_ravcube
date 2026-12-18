# Instalacja i pierwsze użycie

## Wymagania

Przykłady zakładają aplikację Spring Boot z JDK 21. Domyślną wersją projektu jest Boot 4.2.0. JCube wspiera też Boot 3.5.6. Aktualną macierz znajdziesz w [zgodności wersji](../getting-started/versions.md).

## 1. Dostęp do pakietów

Z Maven Central można pobierać opublikowane tam pakiety bez tokena. W `settings.gradle.kts` wystarczy dodać:

~~~kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
~~~

Maven ma Central domyślnie skonfigurowane.

Wersje z gałęzi `release/*` można opublikować w Maven Central ręcznie przez workflow Release JCube. Publikacja korzysta z gotowych artefaktów udanego wydania. Dostępność pakietów zależy od pomyślnego zakończenia publikacji. Dla wydań dostępnych wyłącznie w GitHub Packages użyj konfiguracji poniżej.

<details>
<summary>Pobieranie z GitHub Packages</summary>

Ustaw `GITHUB_ACTOR` i `GITHUB_TOKEN`. Token musi mieć dostęp do odczytu pakietów. Przechowuj go w sekretach środowiska lub CI.

W Gradle dodaj do sekcji `repositories`:

~~~kotlin
maven("https://maven.pkg.github.com/knosero/jcube") {
    credentials {
        username = providers.environmentVariable("GITHUB_ACTOR").orNull
        password = providers.environmentVariable("GITHUB_TOKEN").orNull
    }
}
~~~

W Maven dodaj repozytorium w `pom.xml`.

~~~xml
<repositories>
  <repository>
    <id>jcube</id>
    <url>https://maven.pkg.github.com/knosero/jcube</url>
  </repository>
</repositories>
~~~

W `~/.m2/settings.xml` użyj tego samego identyfikatora.

~~~xml
<settings>
  <servers>
    <server>
      <id>jcube</id>
      <username>${env.GITHUB_ACTOR}</username>
      <password>${env.GITHUB_TOKEN}</password>
    </server>
  </servers>
</settings>
~~~

</details>

## 2. Importuj BOM

BOM JCube ustala wersje bibliotek i modułów testowych. Zastąp przykładową wersję wersją wydania JCube, którego używasz.

~~~kotlin
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    implementation(platform("org.springframework.cloud:spring-cloud-dependencies:2026.0.0"))
    implementation(platform("com.ravcube.jcube:bom:1.2.3"))
    implementation("com.ravcube.jcube.lib.cache:api")
}
~~~

Wersje Spring dopasuj do aplikacji zgodnie z [macierzą wersji](versions.md). BOM Cloud dodaj, gdy korzystasz z integracji Spring Cloud. Jeśli aplikacja już zarządza tymi wersjami, zachowaj jej konfigurację.

W Maven zaimportuj BOM w `dependencyManagement`. Spring Boot powinien być zarządzany przez rodzica Boot lub jego BOM. Dla integracji Cloud dodaj też BOM zgodny z wersją Boot.

~~~xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-dependencies</artifactId>
      <version>4.2.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.cloud</groupId>
      <artifactId>spring-cloud-dependencies</artifactId>
      <version>2026.0.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
    <dependency>
      <groupId>com.ravcube.jcube</groupId>
      <artifactId>bom</artifactId>
      <version>1.2.3</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
<dependencies>
  <dependency>
    <groupId>com.ravcube.jcube.lib.cache</groupId>
    <artifactId>api</artifactId>
  </dependency>
</dependencies>
~~~

Jeśli używasz `spring-boot-starter-parent`, możesz pominąć import `spring-boot-dependencies`.

## 3. Importuj konfigurację

W klasie konfiguracyjnej aplikacji zaimportuj publiczną konfigurację cache.

~~~java
import com.ravcube.jcube.lib.cache.config.CacheApiConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(CacheApiConfiguration.class)
class JcubeConfiguration {}
~~~

Wstrzyknij kontrakt do serwisu.

~~~java
import com.ravcube.jcube.lib.cache.CacheStore;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Service
class ProductCache {
    private final CacheStore cache;

    ProductCache(CacheStore cache) {
        this.cache = cache;
    }

    void save(String id, String value) {
        cache.put("product:" + id, value, Duration.ofMinutes(5));
    }
}
~~~

Bez profilu `redis` cache działa lokalnie. Aby współdzielić dane między instancjami, aktywuj profil `redis` i ustaw adres Redis. Szczegóły pokazuje [Cache](../libraries/cache.md).

## 4. Wybierz kolejne biblioteki

Konfiguracje i profile znajdziesz w [przewodniku konfiguracji](configuration.md).

Przejdź do [katalogu bibliotek](project-map.md) lub skonfiguruj [testy integracyjne](../test-modules/index.md).
