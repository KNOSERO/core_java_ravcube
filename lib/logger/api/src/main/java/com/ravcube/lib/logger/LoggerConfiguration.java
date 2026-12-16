package com.ravcube.lib.logger;

import com.ravcube.lib.logger.core.SpringLoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggerConfiguration {

    @Bean
    public LoggerFactory loggerFactory() {
        return new SpringLoggerFactory();
    }
}
