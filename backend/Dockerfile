FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

COPY . .

RUN mvn dependency:go-offline -B

RUN mvn test -D spring.profiles.active=test

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar /app/backend-0.0.1-SNAPSHOT.jar

EXPOSE 8080
CMD ["java", "-jar", "backend-0.0.1-SNAPSHOT.jar", "--spring.profiles.active=prod"]
