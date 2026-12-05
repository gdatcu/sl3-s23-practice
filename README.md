# SL3 – Sesiunea 23: AI pentru Strategie și Date de Test (hapifyMe)

Proiect Maven de testare API (RestAssured + TestNG + Log4j2 + Allure) pentru **hapifyMe**
(`https://apps.qualiadept.eu/hapifyme/api/v1`), folosit în **Curs 23 – Material auxiliar**.

Ideea sesiunii: **AI-ul propune, tu verifici.** Scenariile și datele de test au fost generate
cu un AI gratuit (prompturi C.I.F.E., vezi [`docs/prompts-cife.md`](docs/prompts-cife.md)),
apoi fiecare rezultat a fost verificat pe API-ul real înainte să devină test.

## Structura proiectului

```
sl3-s23-practice/
├── pom.xml                         (RestAssured, TestNG, Jackson, Allure, Log4j2 – Java 21)
├── .github/workflows/maven-test.yml
├── docs/prompts-cife.md            (prompturile folosite + ce a greșit AI-ul)
└── src/test/
    ├── java/ro/hapifyme/tests/
    │   ├── BaseTest.java
    │   ├── HealthCheckTest.java
    │   ├── RegisterValidationTest.java   (1.3 – scenariile AI verificate)
    │   ├── RegisterBvaTest.java          (3.3 – Boundary Value Analysis din CSV)
    │   ├── LoginTest.java                (2.3 – planul de test pentru login)
    │   ├── AuthMeTest.java               (1.5 – GET /auth/me cu Bearer token)
    │   └── KnownBugsTest.java            (bug-urile reale găsite – pică intenționat)
    └── resources/
        ├── data/register_bva.csv
        ├── log4j2.xml
        └── allure.properties
```

## Testele

| Clasă | Ce verifică | Credențiale? |
|---|---|---|
| `HealthCheckTest` | `GET /health` → 200, `healthy` | Nu |
| `RegisterValidationTest` | 4 cazuri invalide → 422 + mesajul din `errors.<câmp>` | Nu |
| `RegisterBvaTest` | 8 valori de graniță din CSV (2–25 caractere, parolă min. 5) | Da, pentru cazurile valide |
| `LoginTest` | login reușit, parolă greșită, email inexistent, body gol (422) | Da, pentru 2 teste |
| `AuthMeTest` | `/auth/me` fără token, cu token invalid, cu token valid | Da, pentru 1 test |
| `KnownBugsTest` | 3 bug-uri reale – **exclus din rularea normală** | Da |

Fără credențiale, testele care au nevoie de cont sunt **SKIPPED** (nu FAILED).

### Fără conturi noi la fiecare rulare

Niciun test nu creează conturi. Cazurile invalide sunt respinse cu 422. Cazurile **valide** din BVA
sunt trimise cu emailul contului de test: răspunsul **409** („Email is already registered”)
în loc de 422 dovedește că datele au trecut de validare. Este trucul din Curs 23, 3.3.

## Rulare locală

`HAPIFY_USER` este **emailul** contului de test (e nevoie de email pentru trucul cu 409).
Credențialele **nu** se scriu niciodată în cod.

**PowerShell (Windows):**
```powershell
$env:HAPIFY_USER="emailul_contului@example.com"; $env:HAPIFY_PASS="parola"; mvn clean test
```

**Bash (Linux / macOS):**
```bash
HAPIFY_USER="emailul_contului@example.com" HAPIFY_PASS="parola" mvn clean test
```

**IntelliJ:** Run → Edit Configurations… → Environment variables:
`HAPIFY_USER=emailul_contului@example.com;HAPIFY_PASS=parola`

Raportul Allure local: `mvn allure:serve` (după `mvn clean test`).

## Bug-urile cunoscute (`KnownBugsTest`)

| Bug | Comportament actual | Comportament corect |
|---|---|---|
| User enumeration la login | „Invalid credentials” vs. „Invalid email or password” | același mesaj generic |
| JSON trunchiat la login / register | 500 Internal Server Error (pagină HTML) | 400 „Malformed JSON body” |
| `POST /posts/99999999/save` | 200 „Post saved successfully” | 404 (ca la `GET /posts/99999999`) |

Testele descriu comportamentul **corect**, deci pică până se repară bug-urile. Rulare:

```bash
mvn clean test -Dgroups=known-bugs -DexcludedGroups=none
```

Când un test de aici trece, bug-ul a fost reparat: mută testul în clasa lui normală.
Testul pentru postarea salvată anulează singur salvarea (endpoint-ul este toggle).

## GitHub Actions

1. Settings → Secrets and variables → Actions → **New repository secret**:
   `HAPIFY_USER` (emailul) și `HAPIFY_PASS`.
2. Push pe `main` sau Actions → **Run workflow**.
3. Job-ul `test-api` trebuie să fie verde. Job-ul `known-bugs` pică intenționat
   (`continue-on-error`), fără să blocheze workflow-ul.
4. Artefacte: `test-results`, `allure-report` (un singur `index.html`) și `known-bugs-results`.

## Notă despre rețea

Serverul hapifyMe are și o adresă IPv6. Din rețelele doar-IPv4, Java poate da
„Network is unreachable” – de aceea `pom.xml` pornește testele cu `-Djava.net.preferIPv4Stack=true`.
