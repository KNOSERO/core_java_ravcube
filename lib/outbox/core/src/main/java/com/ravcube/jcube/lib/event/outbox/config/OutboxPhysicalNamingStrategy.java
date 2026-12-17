package com.ravcube.jcube.lib.event.outbox.config;

import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

public final class OutboxPhysicalNamingStrategy extends CamelCaseToUnderscoresNamingStrategy {

    private static final String SCHEMA_MARKER = "ravcube_outbox_schema";
    private static final String EVENT_TABLE_MARKER = "ravcube_event_outbox";
    private static final String ATTEMPT_TABLE_MARKER = "ravcube_event_outbox_attempt";

    private final String schema;
    private final String eventTable;
    private final String attemptTable;

    public OutboxPhysicalNamingStrategy(String schema, String eventTable, String attemptTable) {
        this.schema = identifier(schema, "schema");
        this.eventTable = identifier(eventTable, "event-table");
        this.attemptTable = identifier(attemptTable, "attempt-table");
    }

    @Override
    public Identifier toPhysicalSchemaName(Identifier name, JdbcEnvironment jdbcEnvironment) {
        if (is(name, SCHEMA_MARKER)) {
            return Identifier.toIdentifier(schema, name.isQuoted());
        }
        return super.toPhysicalSchemaName(name, jdbcEnvironment);
    }

    @Override
    public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment jdbcEnvironment) {
        if (is(name, EVENT_TABLE_MARKER)) {
            return Identifier.toIdentifier(eventTable, name.isQuoted());
        }
        if (is(name, ATTEMPT_TABLE_MARKER)) {
            return Identifier.toIdentifier(attemptTable, name.isQuoted());
        }
        return super.toPhysicalTableName(name, jdbcEnvironment);
    }

    private boolean is(Identifier name, String marker) {
        return name != null && name.getText().equals(marker);
    }

    private String identifier(String value, String property) {
        if (value == null || !value.matches("[a-z_][a-z0-9_]*")) {
            throw new IllegalArgumentException("Invalid outbox " + property + " identifier: " + value);
        }
        return value;
    }
}
