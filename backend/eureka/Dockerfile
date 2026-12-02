FROM maven:3.9.15-eclipse-temurin-21 AS builder
WORKDIR /build
COPY pom.xml .
COPY eureka/pom.xml eureka/
COPY eureka/src eureka/src
RUN mvn -f eureka/pom.xml package -DskipTests -q

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /build/eureka/target/com-js-smartvolt-eureka-*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]
