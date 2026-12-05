package ro.hapifyme.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Curs 23, 2.3 - planul de test pentru POST /auth/login, cu asteptarile CORECTATE dupa verificarea pe API.
 * (ChatGPT prezisese 400 pentru body gol - API-ul real raspunde 422.)
 */
public class LoginTest extends BaseTest {

    @Test(description = "LOGIN_001 - login reusit cu contul de test")
    @Severity(SeverityLevel.BLOCKER)
    @Description("POST /auth/login cu credentiale corecte: 200 + token JWT in data.token.")
    public void loginWithValidCredentialsReturnsToken() {
        logger.info("Login pentru: " + ciEmail()); // Parola NU se logheaza!
        api()
                .body(loginBody(ciEmail(), ciPassword()))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data.token", notNullValue());
    }

    @Test(description = "LOGIN_003 - parola gresita pentru un cont existent")
    @Severity(SeverityLevel.CRITICAL)
    public void loginWithWrongPasswordReturns401() {
        api()
                .body(loginBody(ciEmail(), "Parola-Gresita-123"))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(401)
                .body("message", equalTo("Invalid email or password"));
    }

    @Test(description = "LOGIN_005 - email inexistent")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Mesajul difera de cel pentru parola gresita - vezi KnownBugsTest (user enumeration).")
    public void loginWithUnknownEmailReturns401() {
        api()
                .body(loginBody("nu.exista.s23@example.com", "Parola-Gresita-123"))
            .when()
                .post("/auth/login")
            .then()
                .statusCode(401)
                .body("message", equalTo("Invalid credentials"));
    }

    @Test(description = "LOGIN_010 - body gol: 422, nu 400 cum presupunea AI-ul")
    @Severity(SeverityLevel.NORMAL)
    public void loginWithEmptyBodyReturns422() {
        api()
                .body("{}")
            .when()
                .post("/auth/login")
            .then()
                .statusCode(422)
                .body("message", equalTo("Email or username and password are required"));
    }
}
