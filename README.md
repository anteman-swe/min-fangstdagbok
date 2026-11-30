# Fiskeexperten
En fiskekarta med AI-analys av fiskebilder

## Kör igång

Krav: Java (se `java.version` i `pom.xml`) och Docker.

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

- `spring-boot-docker-compose` startar PostGIS och Floci (S3) från `compose.yaml` automatiskt.
- PostGIS nås på port **15432** på datorn (inte 5432), så att den inte krockar med en lokalt installerad PostgreSQL.
- Profilen `dev` lägger in ett demokonto: **demo@fiskeexperten.se / demo1234** med fyra exempelfångster.
  Utan profilen skapar du ett konto på `/registrera`.
- Öppna http://localhost:8080

Tailwind byggs av `tailwind-maven-plugin` vid `./mvnw compile` (`static/css/input.css` → `output.css`).
Kör det efter att du ändrat klasser i mallarna.

## Funktioner

- Inloggning och registrering (Spring Security, BCrypt, sessioner i databasen)
- Fångster sparas i PostgreSQL/PostGIS; varje användare ser bara sina egna
- Karta med Leaflet + OpenStreetMap, sök, redigera och radera fångster, bilduppladdning
- Ctrl + scroll för att zooma kartan

## Databas

Flyway äger schemat (`src/main/resources/db/migration`). Ändra aldrig en körd migrering –
lägg till en ny fil (`V3__...sql`). Hibernate kontrollerar bara att entiteterna matchar (`ddl-auto=validate`).

## Bilder i S3 (Floci)

Fångstbilderna sparas i en S3-bucket. Lokalt körs [Floci](https://github.com/floci-io/floci), en gratis
AWS-emulator, i Docker på `localhost:4566`. Bucketen (`fiskeexperten-bilder`) skapas automatiskt
första gången en bild laddas upp.

1. **Uppladdning:** formuläret skickar bilden till appen, som sparar den i S3 med en slumpad nyckel
   (`fangster/<uuid>`). Nyckeln sparas på fångsten i databasen.
2. **Visning:** `<img src="/fangster/5/bild">` → appen kollar att fångsten tillhör den inloggade
   användaren och skickar webbläsaren vidare till en **presignerad länk** direkt till bilden i S3.
   Länken gäller i 10 minuter (`fiskeexperten.s3.lank-giltighet`).

Inställningarna ligger under `fiskeexperten.s3.*` i `application.properties` och kan sättas med
miljövariabler (`S3_ENDPOINT`, `S3_ACCESS_KEY`, `S3_SECRET_KEY`, `S3_BUCKET`). Byt endpoint och nycklar
för att använda riktig AWS S3 eller en annan S3-tjänst – koden är densamma.

Kör utan Docker/S3: sätt `fiskeexperten.bilder.lagring=minne` (bilderna försvinner vid omstart).

### Säkerhet

- Bucketen är **privat**. Bilder kan bara läsas via en signerad länk som appen skapar.
- Länkar skapas bara för den som äger fångsten, och de slutar gälla efter 10 minuter.
- Nycklarna är slumpade (UUID), så andras bilder går inte att gissa sig till.
- Bara fotoformat godkänns (jpg, png, webp, gif, heic), max 10 MB. SVG stoppas eftersom det kan innehålla skript.
- Floci lyssnar bara på `127.0.0.1`, så den nås inte från andra datorer i nätverket.
- Floci godtar **vilka nycklar som helst** (det är en emulator). Använd aldrig riktiga AWS-nycklar
  mot Floci. I riktig drift: egen IAM-användare med rätt bara till bucketen, nycklar via miljövariabler.
- `FLOCI_SERVICES_S3_ENFORCE_AUTH=true` i `compose.yaml` slår på Flocis egen kontroll av privata
  objekt och okända nycklar. Den är avstängd tills vi testat den med appens nycklar.

## Tester

```sh
./mvnw test                                # Java-tester (startar PostGIS och Floci i Docker via Testcontainers)
node --test "src/test/js/**/*.test.js"     # tester för karta.js
```

## Inte klart än

- **AI** – knappen "Identifiera art med AI" är avstängd tills Spring AI är inkopplat.
