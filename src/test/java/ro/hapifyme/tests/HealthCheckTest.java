package ro.hapifyme.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;

/** Smoke test (risc scazut in prioritizarea din 2.5): ruleaza primul, nu are nevoie de credentiale. */
public class HealthCheckTest extends BaseTest {

    @Test(description = "API-ul hapifyMe raspunde si este sanatos")
    @Severity(SeverityLevel.CRITICAL)
    @Description("GET /health trebuie sa intoarca 200 si data.status = healthy.")
    public void testApiIsHealthy() {
        api()
            .when()
                .get("/health")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("data.status", equalTo("healthy"));
    }
}
