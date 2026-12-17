package com.ravcube.jcube.lib.data.config;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;

@SpringBootApplication(scanBasePackages = "com.ravcube.jcube.lib.data")
@AutoConfigurationPackage(basePackages = "com.ravcube.jcube.lib.data.entity")
public class TestApplication {
}
