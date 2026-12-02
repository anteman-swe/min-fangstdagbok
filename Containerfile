# Containerfile för FiskeExperten (Spring Boot)
# Bygg med: podman build -t fiskeexperten .
# Kör med:  podman run -p 8080:8080 -e DB_PASSWORD=... fiskeexperten

FROM eclipse-temurin:25-jdk AS builder

WORKDIR /workspace

# Kopiera Maven-wrapper och pom.xml för att ladda ned beroenden (cache-lager)
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Ladda ned beroenden utan att bygga (för snabbare ombyggnationer)
RUN ./mvnw dependency:go-offline -q

# Kopiera källkod och bygg
COPY src ./src
RUN ./mvnw package -DskipTests -q

# Körningsimage
FROM eclipse-temurin:25-jre

WORKDIR /app

# Kopiera den byggda JAR-filen
COPY --from=builder /workspace/target/*.jar /app/app.jar

# Exponera port
EXPOSE 8080

# Kör applikationen
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
