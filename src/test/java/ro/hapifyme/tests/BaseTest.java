package ro.hapifyme.tests;

import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

/**
 * Clasa de baza pentru toate testele din Sesiunea 23:
 * - Logger Log4j2 si URL-ul API-ului hapifyMe
 * - credentialele contului de test din variabilele de mediu HAPIFY_USER / HAPIFY_PASS
 * - metode ajutatoare pentru body-urile de register / login
 */
public class BaseTest {

    /** URL-ul de baza al API-ului hapifyMe (v1). */
    protected static final String BASE_URL = "https://apps.qualiadept.eu/hapifyme/api/v1";

    protected final Logger logger = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setup(Method method) {
        logger.info("========================================");
        logger.info("Incepere Test: " + method.getName());
        logger.info("========================================");
    }

    /** Cerere JSON, fara token. */
    protected RequestSpecification api() {
        return given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().ifValidationFails();
    }

    /** Cerere cu token (Authorization: Bearer ...), fara body. */
    protected RequestSpecification authorized(String token) {
        return given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .accept(ContentType.JSON)
                .log().ifValidationFails();
    }

    /** Emailul contului de test (HAPIFY_USER). Daca lipseste, testul este SKIPPED, nu FAILED. */
    protected String ciEmail() {
        String value = System.getenv("HAPIFY_USER");
        if (value == null || value.isBlank()) {
            throw new SkipException("Lipseste variabila de mediu HAPIFY_USER (emailul contului de test) - vezi README.");
        }
        return value.trim();
    }

    /** Parola contului de test (HAPIFY_PASS). Nu se logheaza niciodata! */
    protected String ciPassword() {
        String value = System.getenv("HAPIFY_PASS");
        if (value == null || value.isBlank()) {
            throw new SkipException("Lipseste variabila de mediu HAPIFY_PASS - vezi README.");
        }
        return value;
    }

    /** true daca HAPIFY_USER este setat. */
    protected boolean hasCiAccount() {
        String value = System.getenv("HAPIFY_USER");
        return value != null && !value.isBlank();
    }

    /** Email unic, pe domeniul example.com (rezervat pentru teste - nu ajunge la persoane reale). */
    protected static String uniqueEmail() {
        return "sl3.s23." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    }

    protected Map<String, Object> registerBody(String firstName, String lastName, String email, String password) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("first_name", firstName);
        body.put("last_name", lastName);
        body.put("email", email);
        body.put("password", password);
        return body;
    }

    protected Map<String, Object> loginBody(String emailOrUsername, String password) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("log_email", emailOrUsername);
        body.put("log_password", password);
        return body;
    }

    /** Login cu contul de test si intoarce token-ul JWT. */
    protected String loginAndGetToken() {
        return api()
                .body(loginBody(ciEmail(), ciPassword()))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(200)
                .extract().path("data.token");
    }
}
