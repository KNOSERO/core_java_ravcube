package com.ravcube.jcube.lib.security.config;

import com.ravcube.jcube.lib.security.auth.api.AuthController;
import com.ravcube.jcube.lib.security.auth.service.KeycloakAuthService;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("keycloak")
@Import({KeycloakSecurityConfig.class, KeycloakAuthService.class, AuthController.class})
public class SecurityApiConfiguration {
}
