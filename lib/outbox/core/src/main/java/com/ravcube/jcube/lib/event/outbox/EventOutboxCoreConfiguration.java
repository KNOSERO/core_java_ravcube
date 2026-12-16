package com.ravcube.jcube.lib.event.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.lib.data.config.BlazeConfig;
import com.ravcube.jcube.lib.event.outbox.config.OutboxPhysicalNamingStrategy;
import com.ravcube.jcube.lib.event.outbox.repository.OutboxAttemptRepository;
import com.ravcube.jcube.lib.event.outbox.repository.OutboxEventRepository;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(OutboxConnectProperties.class)
@EntityScan(basePackageClasses = com.ravcube.jcube.lib.event.outbox.entity.OutboxEventEntity.class)
@Import(BlazeConfig.class)
public class EventOutboxCoreConfiguration {

    @Bean
    OutboxConnectorRegistrar outboxConnectorRegistrar(
            OutboxConnectProperties properties,
            ObjectMapper json,
            LoggerFactory loggerFactory,
            @Value("${ravcube.event.outbox.schema:public}") String schema,
            @Value("${ravcube.event.outbox.event-table:ravcube_event_outbox}") String table
    ) {
        return new OutboxConnectorRegistrar(properties, json, loggerFactory.getLogger(OutboxConnectorRegistrar.class), schema, table);
    }

    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    ObjectMapper outboxObjectMapper() {
        return new ObjectMapper();
    }

    @Bean
    HibernatePropertiesCustomizer outboxNamingStrategy(
            @Value("${ravcube.event.outbox.schema:public}") String schema,
            @Value("${ravcube.event.outbox.event-table:ravcube_event_outbox}") String eventTable,
            @Value("${ravcube.event.outbox.attempt-table:ravcube_event_outbox_attempt}") String attemptTable
    ) {
        return properties -> properties.put("hibernate.physical_naming_strategy",
                new OutboxPhysicalNamingStrategy(schema, eventTable, attemptTable));
    }

    @Bean
    JpaEventOutboxWriter eventOutboxWriter(
            OutboxEventRepository outboxEvents,
            OutboxAttemptRepository attempts,
            ObjectMapper objectMapper,
            PlatformTransactionManager transactionManager,
            @Value("${ravcube.event.outbox.trusted-event-packages}") String trustedPackages,
            LoggerFactory loggerFactory
    ) {
        List<String> packages = Arrays.stream(trustedPackages.split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .toList();
        return new JpaEventOutboxWriter(outboxEvents, attempts, objectMapper, transactionManager, packages,
                loggerFactory.getLogger(JpaEventOutboxWriter.class));
    }

    @Bean
    EventOutboxRecovery eventOutboxRecovery(
            JpaEventOutboxWriter writer,
            @Value("${ravcube.event.outbox.recovery-stale-after-seconds:120}") long staleAfterSeconds
    ) {
        return new EventOutboxRecovery(writer, staleAfterSeconds);
    }
}
