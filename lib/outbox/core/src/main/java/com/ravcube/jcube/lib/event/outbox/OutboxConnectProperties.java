package com.ravcube.jcube.lib.event.outbox;

import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("ravcube.event.outbox.connect")
record OutboxConnectProperties(
        URI url,
        String name,
        String databaseHost,
        @DefaultValue("5432") int databasePort,
        String databaseName,
        String databaseUser,
        String databasePassword,
        String username,
        String password
) {
    @Override
    public String toString() {
        return "OutboxConnectProperties[name=" + name + "]";
    }
}
