FROM maven:3.9.15-eclipse-temurin-21 AS builder
WORKDIR /build
COPY pom.xml .
COPY ms-asiste-api/pom.xml ms-asiste-api/
COPY ms-asiste-api/src ms-asiste-api/src
RUN mvn -f ms-asiste-api/pom.xml package -DskipTests -q

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /build/ms-asiste-api/target/com-js-smartvolt-asiste-api-*.jar app.jar
EXPOSE 9001
ENTRYPOINT ["java", "-jar", "app.jar"]
