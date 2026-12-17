package com.ravcube.jcube.test.common.env;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.Profiles;

public abstract class BaseEnvironmentPostProcessor
        implements ApplicationListener<ApplicationEnvironmentPreparedEvent>, Ordered {

    @Override
    public final void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
        postProcessEnvironment(event.getEnvironment(), event.getSpringApplication());
    }

    public abstract void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application);

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    protected final boolean isProfileActive(
            ConfigurableEnvironment environment,
            SpringApplication application,
            String profile
    ) {
        return environment.acceptsProfiles(Profiles.of(profile))
                || application.getAdditionalProfiles().contains(profile);
    }

    protected final boolean isEnabled(ConfigurableEnvironment environment, String enabledProperty) {
        return environment.getProperty(enabledProperty, Boolean.class, true);
    }

    protected final void addFirstPropertySource(
            ConfigurableEnvironment environment,
            String propertySourceName,
            Map<String, Object> properties
    ) {
        environment.getPropertySources().addFirst(new MapPropertySource(propertySourceName, properties));
    }
}
