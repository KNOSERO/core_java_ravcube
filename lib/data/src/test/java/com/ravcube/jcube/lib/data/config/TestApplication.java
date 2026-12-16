package com.ravcube.jcube.lib.data.config;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication(scanBasePackages = "com.ravcube.jcube.lib.data")
@EntityScan(basePackages = "com.ravcube.jcube.lib.data.entity")
public class TestApplication {
}
