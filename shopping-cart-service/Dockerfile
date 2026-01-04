FROM eclipse-temurin:21-jre-jammy AS build
ARG JAR_FILE=./target/*.jar
COPY ./target/shopping-cart-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app.jar"]