FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY --from=builder /app/target/weather-sdk-1.0.0.jar app.jar

ENV SDK_MODE=ON_DEMAND
ENTRYPOINT ["java", "-jar", "app.jar"]