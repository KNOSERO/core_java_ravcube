package com.ravcube.jcube.lib.eureka.config;

import com.ravcube.jcube.lib.eureka.client.TestClient;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients(basePackageClasses = TestClient.class)
@SpringBootApplication(scanBasePackages = "com.ravcube.jcube.lib.eureka")
public class EurekaCoreTestApplication {
}
