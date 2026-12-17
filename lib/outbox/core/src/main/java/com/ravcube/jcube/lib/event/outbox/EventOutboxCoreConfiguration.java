package com.ravcube.jcube.lib.event.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravcube.jcube.lib.data.config.BlazeConfig;
import com.ravcube.jcube.lib.event.outbox.config.OutboxPhysicalNamingStrategy;
import com.ravcube.jcube.lib.event.outbox.config.OutboxEntityScanRegistrar;
import com.ravcube.jcube.lib.event.outbox.repository.OutboxAttemptRepository;
import com.ravcube.jcube.lib.event.outbox.repository.OutboxEventRepository;
import com.ravcube.jcube.lib.logger.LoggerFactory;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(OutboxConnectProperties.class)
@Import({BlazeConfig.class, OutboxEntityScanRegistrar.class})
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
    static BeanPostProcessor outboxNamingStrategy(Environment environment) {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessBeforeInitialization(Object bean, String beanName) {
                if (bean instanceof LocalContainerEntityManagerFactoryBean factory) {
                    factory.getJpaPropertyMap().put("hibernate.physical_naming_strategy",
                            new OutboxPhysicalNamingStrategy(
                                    environment.getProperty("ravcube.event.outbox.schema", "public"),
                                    environment.getProperty("ravcube.event.outbox.event-table", "ravcube_event_outbox"),
                                    environment.getProperty("ravcube.event.outbox.attempt-table", "ravcube_event_outbox_attempt")));
                }
                return bean;
            }
        };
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
