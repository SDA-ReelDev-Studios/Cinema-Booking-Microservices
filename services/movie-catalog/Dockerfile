FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/movie-catalogue-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
