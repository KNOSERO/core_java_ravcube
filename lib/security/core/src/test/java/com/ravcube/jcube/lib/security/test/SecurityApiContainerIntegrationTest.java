package com.ravcube.jcube.lib.security.test;

import com.ravcube.jcube.lib.security.auth.api.LoginRequest;
import com.ravcube.jcube.lib.security.auth.api.RefreshTokenRequest;
import com.ravcube.jcube.lib.security.test.support.SecurityApiTestApplication;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.ravcube.jcube.lib.security.test.support.TestPorts.randomAvailablePort;
import static com.ravcube.jcube.test.keycloak.KeycloakTestProfiles.TEST_KEYCLOAK_PROFILE;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ActiveProfiles({"keycloak", TEST_KEYCLOAK_PROFILE})
@SpringBootTest(
        classes = SecurityApiTestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT
)
class SecurityApiContainerIntegrationTest {

    private static final int SERVICE_PORT = randomAvailablePort();

    @DynamicPropertySource
    static void registerServicePort(DynamicPropertyRegistry registry) {
        registry.add("server.port", () -> SERVICE_PORT);
    }

    @Test
    void shouldSupportLoginContextRefreshAndLogout() {
        var login = post("/auth/login", new LoginRequest("admin", "admin"))
                .then().statusCode(200).extract().response();
        String accessToken = login.jsonPath().getString("accessToken");
        String refreshToken = login.jsonPath().getString("refreshToken");
        assertTokenResponse(accessToken, refreshToken);

        var context = given().port(SERVICE_PORT).auth().oauth2(accessToken).get("/test/security/context");
        assertEquals(200, context.statusCode());
        assertFalse(context.jsonPath().getList("roles").isEmpty());
        assertFalse(context.jsonPath().getMap("claims").isEmpty());

        var refreshed = post("/auth/refresh", new RefreshTokenRequest(refreshToken))
                .then().statusCode(200).extract().response();
        String refreshedAccessToken = refreshed.jsonPath().getString("accessToken");
        String refreshedToken = refreshed.jsonPath().getString("refreshToken");
        assertTokenResponse(refreshedAccessToken, refreshedToken);
        assertNotEquals(refreshToken, refreshedToken);

        assertEquals(200, post("/auth/logout", new RefreshTokenRequest(refreshedToken)).statusCode());

        int refreshAfterLogout = post("/auth/refresh", new RefreshTokenRequest(refreshedToken)).statusCode();
        assertTrue(refreshAfterLogout >= 400 && refreshAfterLogout < 500);
    }

    @Test
    void shouldRejectInvalidLogin() {
        assertEquals(401, post("/auth/login", new LoginRequest("admin", "wrong")).statusCode());
    }

    @Test
    void shouldRejectProtectedContextWithoutToken() {
        assertEquals(401, given().port(SERVICE_PORT).get("/test/security/context").statusCode());
    }

    @Test
    void shouldRejectProtectedContextWithMalformedToken() {
        assertEquals(401, given().port(SERVICE_PORT).auth().oauth2("invalid-token").get("/test/security/context").statusCode());
    }

    private static Response post(String path, Object body) {
        return given().port(SERVICE_PORT).contentType(APPLICATION_JSON_VALUE).body(body).post(path);
    }

    private static void assertTokenResponse(String accessToken, String refreshToken) {
        assertTrue(accessToken != null && !accessToken.isBlank());
        assertTrue(refreshToken != null && !refreshToken.isBlank());
    }
}
