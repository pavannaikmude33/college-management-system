# Multi-stage build: Maven + JDK 17 build, slim JRE runtime
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/college-management-system-1.0.0.jar app.jar
EXPOSE 8080
# Provide DB_URL / DB_USERNAME / DB_PASSWORD as environment variables at runtime.
ENTRYPOINT ["java", "-jar", "app.jar"]
