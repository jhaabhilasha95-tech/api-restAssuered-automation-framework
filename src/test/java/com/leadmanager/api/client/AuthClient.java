package com.leadmanager.api.client;

import com.leadmanager.api.config.ApiConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public final class AuthClient {

    private AuthClient() {}

    public static String obtainBearerToken() {
        Response r = given()
                .contentType(ContentType.JSON)
                .body(ApiConfig.validAdminLoginBody())
                .when()
                .post(ApiConfig.uriLogin())
                .then()
                .statusCode(200)
                .extract()
                .response();
        return r.jsonPath().getString("token");
    }
}
