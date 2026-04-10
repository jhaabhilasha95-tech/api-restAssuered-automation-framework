package com.leadmanager.api.tests;

import com.leadmanager.api.client.AuthClient;
import com.leadmanager.api.common.AbstractApiTest;
import com.leadmanager.api.config.ApiConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.testng.Assert.assertNotEquals;

public class LeadsApiTest extends AbstractApiTest {

    private String bearerToken;

    @BeforeClass(alwaysRun = true)
    public void obtainToken() {
        bearerToken = AuthClient.obtainBearerToken();
    }

    private RequestSpecification apiAuthed() {
        return given().header("Authorization", "Bearer " + bearerToken);
    }

    private static Map<String, Object> leadPayload(String name, String email, String notes) {
        return Map.of(
                "name", name,
                "email", email,
                "priority", "Medium",
                "status", "New",
                "isQualified", false,
                "emailOptIn", false,
                "notes", notes);
    }

    private static Map<String, Object> copyLeadPayload(String name, String email, String notes) {
        return new HashMap<>(leadPayload(name, email, notes));
    }

    @Test(description = "GET /api/leads returns paginated list when Authorization Bearer token is valid")
    public void getLeads_withValidToken_returns200() {
        apiAuthed()
                .when()
                .get(ApiConfig.uriLeads())
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("leads", notNullValue())
                .body("total", notNullValue())
                .body("page", notNullValue())
                .body("pageSize", notNullValue())
                .body("leads.size()", lessThanOrEqualTo(10));
    }

    @Test(description = "GET /api/leads respects page and pageSize query params")
    public void getLeads_withPagination_returnsSizedPageAndTotals() {
        int pageSize = 3;
        apiAuthed()
                .queryParam("page", 1)
                .queryParam("pageSize", pageSize)
                .when()
                .get(ApiConfig.uriLeads())
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("page", equalTo(1))
                .body("pageSize", equalTo(pageSize))
                .body("total", notNullValue())
                .body("leads.size()", lessThanOrEqualTo(pageSize));
    }

    @Test(description = "GET /api/leads without Authorization returns 401")
    public void getLeads_withoutAuth_returns401() {
        given()
                .when()
                .get(ApiConfig.uriLeads())
                .then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @Test(description = "GET /api/leads with invalid Bearer token returns 401")
    public void getLeads_invalidToken_returns401() {
        given()
                .header("Authorization", "Bearer not-a-real-token")
                .when()
                .get(ApiConfig.uriLeads())
                .then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @Test(description = "GET /api/leads with raw token (no Bearer prefix) returns 401")
    public void getLeads_authorizationWithoutBearerPrefix_returns401() {
        given()
                .header("Authorization", bearerToken)
                .when()
                .get(ApiConfig.uriLeads())
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("error", containsString("Bearer"));
    }

    @Test(description = "GET /api/leads with wrong auth scheme (e.g. Token instead of Bearer) returns 401")
    public void getLeads_authorizationWrongScheme_returns401() {
        given()
                .header("Authorization", "Token some-value")
                .when()
                .get(ApiConfig.uriLeads())
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("error", containsString("Bearer"));
    }

    @Test(description = "GET /api/leads with syntactic Bearer token but invalid/expired value returns 401")
    public void getLeads_bearerTokenInvalidOrExpired_returns401() {
        given()
                .header("Authorization", "Bearer eyJhbGciOiJIUzI1NiJ9.invalid.signature")
                .when()
                .get(ApiConfig.uriLeads())
                .then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("error", containsString("expired"));
    }

    @Test(description = "POST /api/leads creates a lead when authorized")
    public void createLead_withValidToken_returns201() {
        String uniqueEmail = "api.lead." + UUID.randomUUID() + "@example.com";
        apiAuthed()
                .contentType(ContentType.JSON)
                .body(leadPayload("API Test Lead", uniqueEmail, "created by Rest Assured"))
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("lead.id", notNullValue())
                .body("lead.email", equalTo(uniqueEmail));
    }

    @Test(description = "POST /api/leads without Authorization returns 401")
    public void createLead_withoutAuth_returns401() {
        given()
                .contentType(ContentType.JSON)
                .body(leadPayload("X", "x@example.com", ""))
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(401)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/leads with empty JSON body returns 400")
    public void createLead_emptyJsonBody_returns400() {
        apiAuthed()
                .contentType(ContentType.JSON)
                .body(Map.of())
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(400)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/leads with invalid body returns 400")
    public void createLead_emptyName_returns400() {
        apiAuthed()
                .contentType(ContentType.JSON)
                .body(leadPayload("", "invalid-body@example.com", ""))
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(400)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/leads rejects invalid email format with 400")
    public void createLead_invalidEmailFormat_returns400() {
        apiAuthed()
                .contentType(ContentType.JSON)
                .body(leadPayload("Invalid Email Lead", "not-a-valid-email", ""))
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("errors[0].field", equalTo("email"));
    }

    @Test(description = "POST /api/leads rejects invalid priority value with 400 when API validates enums")
    public void createLead_invalidPriority_returns400() {
        String uniqueEmail = "api.badpri." + UUID.randomUUID() + "@example.com";
        Map<String, Object> body = copyLeadPayload("Bad Priority Lead", uniqueEmail, "");
        body.put("priority", "UltraHyperCritical");

        apiAuthed()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(400)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/leads rejects invalid status value with 400 when API validates enums")
    public void createLead_invalidStatus_returns400() {
        String uniqueEmail = "api.badstat." + UUID.randomUUID() + "@example.com";
        Map<String, Object> body = copyLeadPayload("Bad Status Lead", uniqueEmail, "");
        body.put("status", "Quantum");

        apiAuthed()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(400)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/leads with broken JSON body returns 500")
    public void createLead_malformedJson_returns500() {
        apiAuthed()
                .contentType(ContentType.JSON)
                .body("{")
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(500)
                .body("success", equalTo(false));
    }

    @Test(description = "POST /api/leads twice with same email: current API allows duplicates (both 201)")
    public void createLead_duplicateEmail_allowedByApi_bothReturn201WithDistinctIds() {
        String email = "dup.api." + UUID.randomUUID() + "@example.com";
        String id1 = apiAuthed()
                .contentType(ContentType.JSON)
                .body(leadPayload("Duplicate A", email, ""))
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(201)
                .body("success", equalTo(true))
                .extract().path("lead.id");

        String id2 = apiAuthed()
                .contentType(ContentType.JSON)
                .body(leadPayload("Duplicate B", email, ""))
                .when()
                .post(ApiConfig.uriLeads())
                .then()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("lead.email", equalTo(email))
                .extract().path("lead.id");

        assertNotEquals(id1, id2);
    }
}
