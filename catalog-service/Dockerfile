FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
ARG JAR_FILE=catalog-service/target/catalog-service-1.0.0-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
