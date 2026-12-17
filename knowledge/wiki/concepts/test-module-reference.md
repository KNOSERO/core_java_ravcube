---
type: concept
title: "Konfiguracja modułów testowych"
updated: "2026-12-16"
tags: [testing, testcontainers]
---

# Konfiguracja modułów testowych

Moduły [test](../../../test) są publikowane w GitHub Packages jako
`com.ravcube.jcube.test:<moduł>`. [BOM](../../../bom/build.gradle.kts)
zarządza ich wersjami. [Przewodnik](../../../docs/test-modules/index.md)
pokazuje instalację i profile. Profile uruchamiają odpowiednie
źródła właściwości Spring. Stałe profili znajdują się w klasach
`*TestProfiles` modułów.

| Moduł | Konfiguracja i zastosowanie |
| --- | --- |
| [common](../../../test/common) | Współdzielone kontenery, klastry i procesory środowiska. Obraz współdzielonego kontenera jest ustalany na czas życia JVM. |
| [awaitility](../../../test/awaitility) | `Eventually.until`, `untilAsserted`, `untilSucceeds` i `untilThrows` czekają na warunek z limitem czasu. |
| [redis](../../../test/redis) | Profil testowy ustawia host i port; obraz zmienia `ravcube.testcontainers.redis.image`. |
| [kafka](../../../test/kafka) | Ustawia adres brokera, grupę testową i odczyt od początku. Obraz zmienia `ravcube.testcontainers.kafka.image`. |
| [postgresql](../../../test/postgresql) | Ustawia JDBC Testcontainers i `create-drop`. Wersja, baza i dane dostępu są pod `ravcube.testcontainers.postgres.*`. |
| [elasticsearch](../../../test/elasticsearch) | Ustawia `ravcube.search.uris`; obraz zmienia `ravcube.testcontainers.elasticsearch.image`. |
| [keycloak](../../../test/keycloak) | Ustawia adres realm. Obraz i realm zmieniają `ravcube.testcontainers.keycloak.image` oraz `ravcube.testcontainers.keycloak.realm`. |
| [eureka](../../../test/eureka) | Ustawia adresy serwerów i dostawcę instancji dla testów. Liczbę serwerów zmienia `ravcube.testcontainers.eureka.count`. |

Wspólna sieć Kafka i PostgreSQL pozwala Kafka Connect połączyć się z bazą.
Przy testach outboxa aktywuj oba profile testowe. Ustawienie
`ravcube.testcontainers.<nazwa>.enabled=false` wyłącza uruchamianie kontenera,
jeśli test korzysta z zewnętrznej usługi.

Testy wymagające rzeczywistej integracji używają kontenerów. Składanie
predykatów i inne czyste reguły można sprawdzać bez uruchamiania usług.
