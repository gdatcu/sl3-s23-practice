package ro.hapifyme.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Bug-urile REALE gasite in Curs 23 prin "AI-ul propune, tu verifici".
 * Testele descriu comportamentul CORECT, deci PICA cat timp bug-urile exista.
 *
 * Grupul "known-bugs" este exclus din rularea normala (vezi pom.xml). Rulare:
 *   mvn test -Dgroups=known-bugs -DexcludedGroups=none
 * Cand un test de aici trece, bug-ul a fost reparat: muta testul in clasa lui normala.
 */
public class KnownBugsTest extends BaseTest {

    @Test(groups = "known-bugs", description = "Bug 1 (2.3): mesaje diferite la login -> user enumeration")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Email inexistent si parola gresita trebuie sa primeasca ACELASI mesaj generic (recomandare OWASP).")
    public void loginErrorMessagesShouldBeIdentical() {
        String unknownUser = api()
                .body(loginBody("nu.exista.s23@example.com", "Parola-Gresita-123"))
                .post("/auth/login")
                .path("message");
        String wrongPassword = api()
                .body(loginBody(ciEmail(), "Parola-Gresita-123"))
                .post("/auth/login")
                .path("message");

        logger.info("Email inexistent: '" + unknownUser + "' | Parola gresita: '" + wrongPassword + "'");
        Assert.assertEquals(unknownUser, wrongPassword,
                "User enumeration: mesajele diferite arata ce emailuri au cont in aplicatie");
    }

    @Test(groups = "known-bugs", description = "Bug 2 (2.3): JSON trunchiat la login -> 500 in loc de 400")
    @Severity(SeverityLevel.NORMAL)
    public void malformedJsonOnLoginShouldReturn400() {
        Response response = api()
                .body("{\"log_email\":\"test_automat\",")
                .post("/auth/login");

        Assert.assertEquals(response.statusCode(), 400,
                "Un JSON invalid trebuie respins cu 400 (Malformed JSON body), nu cu o exceptie netratata pe server");
    }

    @Test(groups = "known-bugs", description = "Bug 2 (2.3): JSON trunchiat la register -> 500 in loc de 400")
    @Severity(SeverityLevel.NORMAL)
    public void malformedJsonOnRegisterShouldReturn400() {
        Response response = api()
                .body("{\"first_name\":\"Jo\",")
                .post("/auth/register");

        Assert.assertEquals(response.statusCode(), 400,
                "Un JSON invalid trebuie respins cu 400 (Malformed JSON body), nu cu o exceptie netratata pe server");
    }

    @Test(groups = "known-bugs", description = "Bug 3 (2.7): salvarea unei postari inexistente -> 200 in loc de 404")
    @Severity(SeverityLevel.NORMAL)
    @Description("GET /posts/99999999 intoarce corect 404, dar POST /posts/99999999/save confirma salvarea.")
    public void saveNonExistingPostShouldReturn404() {
        String token = loginAndGetToken();
        Response response = authorized(token).post("/posts/99999999/save");

        try {
            Assert.assertEquals(response.statusCode(), 404,
                    "Postarea 99999999 nu exista - API-ul nu ar trebui sa confirme salvarea ei");
        } finally {
            // Endpoint-ul este toggle: daca bug-ul a "salvat" postarea, o scoatem din lista contului de test
            if (response.statusCode() == 200 && Boolean.TRUE.equals(response.path("data.is_saved"))) {
                authorized(token).post("/posts/99999999/save");
                logger.warn("Am anulat salvarea postarii inexistente (cleanup).");
            }
        }
    }
}
