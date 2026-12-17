# Wspólna infrastruktura

`common` zawiera klasy bazowe obsługi profili testowych, współdzielone kontenery i sieć testową. Pozostałe moduły kontenerowe dołączają go automatycznie.

~~~kotlin
dependencies {
    testImplementation("com.ravcube.jcube.test:common")
}
~~~

<details>
<summary>Maven</summary>

~~~xml
<dependency>
  <groupId>com.ravcube.jcube.test</groupId>
  <artifactId>common</artifactId>
  <scope>test</scope>
</dependency>
~~~

</details>

Użyj bezpośrednio, gdy tworzysz własną integrację testową opartą o `BaseTestcontainerEnvironmentPostProcessor`. Dla gotowych usług wybierz odpowiedni moduł z [katalogu testowego](index.md).
