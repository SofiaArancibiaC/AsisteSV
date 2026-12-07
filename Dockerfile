# ---------- Etapa 1: Build del microservicio ----------
FROM maven:3.9.15-eclipse-temurin-21 AS builder
WORKDIR /build
COPY backend/pom.xml backend/pom.xml
COPY backend/ms-asiste-api/pom.xml backend/ms-asiste-api/pom.xml
COPY backend/ms-asiste-api/src backend/ms-asiste-api/src
RUN mvn -f backend/ms-asiste-api/pom.xml package -DskipTests -q

# ---------- Etapa 2: Runtime ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /build/backend/ms-asiste-api/target/*.jar app.jar
EXPOSE 9001
ENTRYPOINT ["java", "-jar", "app.jar"]
