# Prompturile C.I.F.E. din Curs 23

Prompturile cu care am generat scenariile și datele din acest proiect. Le-am rulat în
**ChatGPT – varianta gratuită, fără cont**. Orice rezultat marcat cu (?) a fost verificat
pe API-ul real înainte să devină test.

> ⚠️ Nu pune niciodată în prompt token-uri, parole reale sau date de producție.

## 1. Scenarii pentru POST /auth/register (Curs 23, 1.3) → `RegisterValidationTest`

```text
Acționează ca un Expert QA Automation specializat în testarea API. Lucrezi la aplicația 'hapifyMe' (REST API, doar JSON). Emailul trebuie să fie unic în baza de date. Nu cunoaștem regulile exacte de validare – nu le inventa.

Analizează request-ul JSON de mai jos pentru endpoint-ul POST /auth/register. Generează o listă de scenarii de testare (TC) care să acopere cazurile Happy Path, Negative Testing și Edge Cases (limite).

Prezintă rezultatul într-un tabel cu coloanele: ID, Tip Test (Pozitiv/Negativ), Descriere Scenariu, Payload (JSON simplificat), Rezultat Așteptat (HTTP Status). Marchează cu (?) orice rezultat care nu reiese din documentație.

Constrângere: Răspunsurile documentate sunt 201 (creat), 409 (email existent) și 422 (validare). Nu folosi alte coduri de status fără să le marchezi cu (?).
Exemplu de output dorit:
TC01 | Negativ | Înregistrare fără email | {"email": ""} | 422 Unprocessable Entity

Request:
POST https://apps.qualiadept.eu/hapifyme/api/v1/auth/register
Content-Type: application/json

{
  "first_name": "John",
  "last_name": "Doe",
  "email": "user_123@example.com",
  "password": "xkc{)}lHF2lH"
}
```

## 2. Boundary Value Analysis (Curs 23, 3.3) → `register_bva.csv` + `RegisterBvaTest`

```text
Generează un CSV pentru Boundary Value Analysis pe POST /auth/register, cu coloanele: case, first_name, last_name, password, expected_status. Limite: first_name și last_name între 2 și 25 de caractere, password minim 5 caractere. Pentru fiecare limită: o valoare chiar la limită și una imediat în afara ei. expected_status: 201 dacă datele sunt valide, 422 dacă nu.
```

## 3. Ce a greșit AI-ul (și de ce verificăm)

| Scenariu | AI a presupus | API-ul real |
|---|---|---|
| Prenume de 1 caracter | 201 (?) | 422 – limita reală e 2–25 |
| Body gol la login | 400 | 422 |
| JSON trunchiat la login | 400 | **500** – bug (`KnownBugsTest`) |
| Email inexistent vs. parolă greșită | mesaje generice | mesaje diferite – bug (`KnownBugsTest`) |
