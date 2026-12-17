package com.ravcube.jcube.lib.security.test.support;

import com.ravcube.jcube.lib.security.config.SecurityApiConfiguration;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootConfiguration
@EnableAutoConfiguration
@Import({SecurityApiConfiguration.class, SecurityContextTestController.class})
public class SecurityApiTestApplication {
}
