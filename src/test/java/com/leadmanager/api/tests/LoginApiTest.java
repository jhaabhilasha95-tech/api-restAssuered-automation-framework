package com.leadmanager.api.tests;

import com.leadmanager.api.common.AbstractApiTest;
import com.leadmanager.api.config.ApiConfig;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class LoginApiTest extends AbstractApiTest {

    private static final String MALFORMED_JSON = "{\"email\":\"admin@company.com\",\"password\":";

    @Test(description = "POST /api/login succeeds with valid credentials and returns a JWT")
    public void login_success_returnsTokenAndProfileFields() {
        given()
                .contentType(ContentType.JSON)
                .body(ApiConfig.validAdminLoginBody())
                .when()
                .post(ApiConfig.uriLogin())
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("token", notNullValue())
                .body("email", equalTo(ApiConfig.adminEmail()));
    }

    @Test(description = "POST /api/login rejects unknown / non-existent email with 401")
    public void login_unknownEmail_returns401() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "email", "no-such-user." + System.nanoTime() + "@example.com",
                        "password", ApiConfig.adminPassword()))
                .when()
                .post(ApiConfig.uriLogin())
                .then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/login rejects wrong password with 401")
    public void login_invalidPassword_returns401() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "email", ApiConfig.adminEmail(),
                        "password", "wrong-password"))
                .when()
                .post(ApiConfig.uriLogin())
                .then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/login rejects empty credentials with 400")
    public void login_missingCredentials_returns400() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of())
                .when()
                .post(ApiConfig.uriLogin())
                .then()
                .statusCode(400)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/login with broken JSON body is rejected (server error)")
    public void login_malformedJson_returns500() {
        given()
                .contentType(ContentType.JSON)
                .body(MALFORMED_JSON)
                .when()
                .post(ApiConfig.uriLogin())
                .then()
                .statusCode(500)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/login with Content-Type application/xml does not parse JSON body as login")
    public void login_wrongContentTypeXml_returns500() {
        given()
                .contentType(ContentType.XML)
                .body("<login><email>admin@company.com</email></login>")
                .when()
                .post(ApiConfig.uriLogin())
                .then()
                .statusCode(500)
                .body("success", equalTo(false));
    }
}
