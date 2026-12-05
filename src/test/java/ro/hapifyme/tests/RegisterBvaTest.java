package ro.hapifyme.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.equalTo;

/**
 * Curs 23, 3.3 - Boundary Value Analysis pe limitele reale ale POST /auth/register:
 * first_name / last_name intre 2 si 25 de caractere, parola de minim 5 caractere.
 * Datele vin din src/test/resources/data/register_bva.csv (generat cu AI, verificat pe API).
 */
public class RegisterBvaTest extends BaseTest {

    private static final String CSV = "data/register_bva.csv";

    @DataProvider(name = "bva")
    public Object[][] bva() throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(CSV)) {
            if (in == null) {
                throw new IllegalStateException("Nu gasesc fisierul " + CSV + " in src/test/resources");
            }
            List<String> lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .lines()
                    .filter(line -> !line.isBlank())
                    .collect(Collectors.toList());

            // Sarim peste header: case,first_name,last_name,password,expected_status
            return lines.stream()
                    .skip(1)
                    .map(line -> line.split(",", -1))
                    .map(c -> new Object[] {c[0].trim(), c[1].trim(), c[2].trim(), c[3].trim(), Integer.parseInt(c[4].trim())})
                    .toArray(Object[][]::new);
        }
    }

    @Test(dataProvider = "bva", description = "BVA pe POST /auth/register (date din CSV)")
    @Severity(SeverityLevel.NORMAL)
    @Description("Valorile chiar la limita si imediat in afara ei. Cazurile valide sunt verificate fara sa cream conturi noi.")
    public void registerBoundaryValues(String caseId, String firstName, String lastName, String password, int expectedStatus) {
        logger.info("Caz BVA: " + caseId + " -> asteptat " + expectedStatus);

        if (expectedStatus == 201) {
            // Truc din 3.3: un caz VALID trimis cu emailul contului de test primeste 409 (email existent).
            // 409 in loc de 422 dovedeste ca datele au trecut de validare - si nu cream un cont nou la fiecare rulare.
            api()
                    .body(registerBody(firstName, lastName, ciEmail(), password))
                .when()
                    .post("/auth/register")
                .then()
                    .statusCode(409)
                    .body("errors.email", equalTo("Email already in use"));
        } else {
            // Pentru cazurile invalide folosim tot emailul contului de test (daca exista):
            // daca un rand din CSV e gresit si datele sunt de fapt valide, primim 409, nu un cont nou.
            String email = hasCiAccount() ? ciEmail() : uniqueEmail();
            api()
                    .body(registerBody(firstName, lastName, email, password))
                .when()
                    .post("/auth/register")
                .then()
                    .statusCode(expectedStatus)
                    .body("success", equalTo(false));
        }
    }
}
