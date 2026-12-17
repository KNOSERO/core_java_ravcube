package com.ravcube.jcube.test.postgresql;

import com.ravcube.jcube.test.common.container.SharedContainer;
import com.ravcube.jcube.test.common.container.TestContainerNetwork;
import com.ravcube.jcube.test.common.env.BaseEnvironmentPostProcessor;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.testcontainers.postgresql.PostgreSQLContainer;

public final class PostgresqlTestEnvironmentPostProcessor
        extends BaseEnvironmentPostProcessor implements PostgresqlTestcontainerConstants {

    private static final Map<Settings, Database> DATABASES = new ConcurrentHashMap<>();

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (!isProfileActive(environment, application, POSTGRESQL_PROFILE)) {
            return;
        }

        String version = environment.getProperty(POSTGRESQL_VERSION_PROPERTY, DEFAULT_POSTGRESQL_VERSION);
        String database = environment.getProperty(POSTGRESQL_DATABASE_PROPERTY, DEFAULT_POSTGRESQL_DATABASE);
        String username = environment.getProperty(POSTGRESQL_USERNAME_PROPERTY, DEFAULT_POSTGRESQL_USERNAME);
        String password = environment.getProperty(POSTGRESQL_PASSWORD_PROPERTY, DEFAULT_POSTGRESQL_PASSWORD);

        if (isProfileActive(environment, application, "test-kafka")) {
            Database databaseContainer = DATABASES.computeIfAbsent(
                    new Settings(version, database, username, password), ignored -> new Database());
            PostgreSQLContainer container = databaseContainer.container.start("postgres:" + version,
                    image -> new PostgreSQLContainer(image)
                            .withDatabaseName(database)
                            .withUsername(username)
                            .withPassword(password)
                            .withNetwork(TestContainerNetwork.get())
                            .withNetworkAliases(databaseContainer.host)
                            .withCommand("postgres", "-c", "wal_level=logical"),
                    PostgreSQLContainer::isRunning, "ravcube-test-postgres-stop");
            addFirstPropertySource(environment, PROPERTY_SOURCE_NAME, Map.of(
                    "spring.datasource.url", container.getJdbcUrl(),
                    "spring.datasource.username", username,
                    "spring.datasource.password", password,
                    "spring.datasource.driver-class-name", "org.postgresql.Driver",
                    "spring.jpa.hibernate.ddl-auto", "create-drop",
                    "ravcube.testcontainers.postgres.network-host", databaseContainer.host,
                    "ravcube.testcontainers.postgres.database", database));
            return;
        }

        addFirstPropertySource(
                environment,
                PROPERTY_SOURCE_NAME,
                Map.of(
                        "spring.datasource.url", "jdbc:tc:postgresql:%s:///%s".formatted(version, database),
                        "spring.datasource.username", username,
                        "spring.datasource.password", password,
                        "spring.datasource.driver-class-name", "org.testcontainers.jdbc.ContainerDatabaseDriver",
                        "spring.jpa.hibernate.ddl-auto", "create-drop"
                )
        );
    }

    private record Settings(String version, String database, String username, String password) {
    }

    private static final class Database {
        private final String host = "postgres-" + UUID.randomUUID();
        private final SharedContainer<PostgreSQLContainer> container = new SharedContainer<>();
    }
}
