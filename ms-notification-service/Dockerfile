# Etape 1 : compiler le projet avec Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# Etape 2 : image legere avec seulement le .jar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/ms-notification-service.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
