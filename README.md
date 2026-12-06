# Fiskeexperten – kombinerat

Fångstdagbok på kartan med AI-analys av fiskebilder. Detta repo kombinerar funktionaliteten från
**min-fangstdagbok** (inloggning, fångstdagbok med karta, CRUD för fångster, PostGIS-positioner)
med techstacken från **anteman-fiskexperten** (Thymeleaf + Tailwind CSS, Spring Security +
OAuth2 Client, Session JDBC, Lombok, Docker Compose med PostGIS). *OBS: Byggt och testat med Java 25
på detta system (anteman anger Java 27).*

## Kör igång

Krav: Java 21+, Maven, Docker (för PostGIS via Docker Compose).

```sh
# Starta PostGIS-databasen
docker compose up -d

# Sätt databaslösenordet
export DB_PASSWORD=byt_till_ett_starkt_losenord

# Bygg och kör
./mvnw spring-boot:run
```

Öppna sedan http://localhost:8080

## Artförslag med Gemini

Artförslag är avstängda som standard. För att aktivera funktionen lokalt,
sätt `SPRING_AI_MODEL_CHAT=google-genai` och ange din egen Gemini-nyckel
i `GEMINI_API_KEY` under Environment variables i IntelliJ. Starta sedan
om appen. Fältet Active profiles kan vara tomt.

När du klickar på **Föreslå art** skickas den valda bilden till Google Gemini.
Kontrollera artförslaget innan du sparar fångsten.

## Teknikstack

| Komponent | Teknik |
|-----------|--------|
| Språk | Java 25 (anteman anger 27) |
| Ramverk | Spring Boot 4.2.0 |
| Mallmotor | Thymeleaf + Tailwind CSS |
| Säkerhet | Spring Security + OAuth2 Client, Session JDBC |
| Databas | PostgreSQL + PostGIS (via Docker Compose) |
| ORM | Spring Data JPA + Hibernate Spatial |
| Migreringar | Flyway |
| Byggverktyg | Maven |
| Test | Spring Boot Test, Testcontainers |

## Struktur

```
src/main/java/se/fiskeexperten/
├── FiskeexpertenApplication.java
├── config/           ← Säkerhetskonfiguration
├── controller/       ← Webbf controlerar (/karta, /fangster, /login, …)
├── model/            ← JPA-entiteter (Fangst, Anvandare)
├── repository/       ← Spring Data-repositories
├── service/          ← Affärslogik
└── security/         ← OAuth2 / säkerhetskomponenter

src/main/resources/
├── templates/        ← Thymeleaf-mallar
├── static/css/       ← Tailwind-indata och kompilerad CSS
├── static/js/        ← Leaflet-kartan och panel-logik
└── db/migration/     ← Flyway SQL-migreringar
```

## Databas

Tabellerna skapas av **Flyway** vid start (`src/main/resources/db/migration`). PostGIS-tillägget måste finnas
i databasen (postgis-containern skapar det automatiskt).

| Miljövariabel | Standardvärde |
|---------------|---------------|
| `DB_PASSWORD` | `byt_till_ett_starkt_losenord` |
