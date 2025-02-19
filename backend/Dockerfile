FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

COPY . .

RUN mvn dependency:go-offline -B
RUN mvn test

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN apt update && apt install -y maven

COPY --from=build /app/target/backend-0.0.1-SNAPSHOT.jar /app/backend-0.0.1-SNAPSHOT.jar

COPY --from=build /app/pom.xml /app/pom.xml
COPY --from=build /app/src/test /app/src/test

EXPOSE 8080
CMD ["java", "-jar", "backend-0.0.1-SNAPSHOT.jar", "--spring.profiles.active=prod"]
