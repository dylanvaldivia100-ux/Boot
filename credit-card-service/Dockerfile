# ─── Stage 1: Build ───────────────────────────────────────────────────────────
# Maven compiles the source code inside Docker.
# pom.xml is copied first so the dependency layer is cached separately:
# if only src/ changes, Docker reuses the downloaded-dependencies layer.
FROM maven:3.9-eclipse-temurin-17-alpine AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B --no-transfer-progress

COPY src ./src
RUN mvn clean package -DskipTests -B --no-transfer-progress

# ─── Stage 2: Runtime ─────────────────────────────────────────────────────────
# Only the JRE and the compiled JAR end up in the final image.
# This keeps the image small (~180 MB vs ~500 MB with the full JDK+Maven).
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=builder /app/target/credit-card-service-1.0.0-SNAPSHOT.jar app.jar

EXPOSE 8084

ENTRYPOINT ["java", "-jar", "app.jar"]
