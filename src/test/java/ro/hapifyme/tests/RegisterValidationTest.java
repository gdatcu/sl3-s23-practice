package ro.hapifyme.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

/**
 * Curs 23, 1.3 - "Pasul 5: Verificarea pe API-ul real".
 * Scenariile propuse de AI (ChatGPT gratuit), cu rezultatul CONFIRMAT pe API-ul real.
 * Toate datele sunt invalide, deci niciun test nu creeaza conturi noi.
 */
public class RegisterValidationTest extends BaseTest {

    @DataProvider(name = "invalidRegistrations")
    public Object[][] invalidRegistrations() {
        // scenariu, first_name, last_name, email (null = email unic), password, campul cu eroare, mesajul asteptat
        return new Object[][] {
            {"TC05 - email gol", "John", "Doe", "", "Secret123!", "email", "Invalid email address"},
            {"TC10 - email invalid", "John", "Doe", "invalid-email", "Secret123!", "email", "Invalid email address"},
            {"TC22 - prenume de 1 caracter (AI-ul prezisese 201!)", "A", "Doe", null, "Secret123!",
                    "first_name", "First name must be between 2 and 25 characters"},
            {"TC25 - parola de 1 caracter", "John", "Doe", null, "a",
                    "password", "Password must be at least 5 characters long"},
        };
    }

    @Test(dataProvider = "invalidRegistrations", description = "POST /auth/register respinge datele invalide cu 422")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Codul documentat pentru erori de validare este 422 (nu 400), iar errors.<camp> explica motivul.")
    public void registerWithInvalidDataReturns422(String scenario, String firstName, String lastName, String email,
                                                  String password, String field, String expectedMessage) {
        logger.info("Scenariu: " + scenario);
        String finalEmail = (email == null) ? uniqueEmail() : email;

        api()
                .body(registerBody(firstName, lastName, finalEmail, password))
            .when()
                .post("/auth/register")
            .then()
                .statusCode(422)
                .body("success", equalTo(false))
                .body("errors." + field, equalTo(expectedMessage));
    }
}
