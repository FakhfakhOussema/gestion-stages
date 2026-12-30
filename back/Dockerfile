# 1. Compiler l'application avec Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -q package -DskipTests

# 2. Garder seulement Java et le fichier jar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/gestion-stages-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
