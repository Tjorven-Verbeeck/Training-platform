FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

FROM maven:3.9.6-eclipse-temurin-21 AS test
WORKDIR /app

COPY --from=build /app /app

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar /app/backend-0.0.1-SNAPSHOT.jar

EXPOSE 8080
CMD ["java", "-jar", "backend-0.0.1-SNAPSHOT.jar", "--spring.profiles.active=prod"]
