package ro.hapifyme.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.notNullValue;

/** Curs 23, 1.5 - activitatea practica: GET /auth/me cu Bearer token. */
public class AuthMeTest extends BaseTest {

    @Test(description = "GET /auth/me fara token -> 401")
    @Severity(SeverityLevel.CRITICAL)
    public void meWithoutTokenReturns401() {
        given()
                .baseUri(BASE_URL)
            .when()
                .get("/auth/me")
            .then()
                .statusCode(401)
                .body("message", containsString("Missing Bearer token"));
    }

    @Test(description = "GET /auth/me cu token invalid -> 401")
    @Severity(SeverityLevel.CRITICAL)
    public void meWithInvalidTokenReturns401() {
        authorized("abc.def.ghi")
            .when()
                .get("/auth/me")
            .then()
                .statusCode(401)
                .body("message", equalTo("Unauthorized: Invalid or expired token"));
    }

    @Test(description = "GET /auth/me cu token valid -> profilul contului de test")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Token-ul vine din POST /auth/login; emailul din raspuns trebuie sa fie al contului logat.")
    public void meWithValidTokenReturnsProfile() {
        String token = loginAndGetToken();

        authorized(token)
            .when()
                .get("/auth/me")
            .then()
                .statusCode(200)
                .body("data.user.username", notNullValue())
                .body("data.user.email", equalToIgnoringCase(ciEmail()));
    }
}
