# Build
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Run
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENV USER1=admin1
ENV USER2=admin2
ENV PASSWORD1={noop}admin
ENV RATE_LIMIT_TOKEN=2
ENV RATE_LIMIT_CAPACITY=2
ENTRYPOINT ["java", "-jar", "app.jar"]