# Stage 1: Build the application using Maven directly
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
# Copy only the pom.xml first to download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline
# Copy the source code and build
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre
WORKDIR /app
# Copy the jar from the build stage (using wildcard so the exact name doesn't matter)
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]