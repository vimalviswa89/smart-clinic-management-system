# syntax=docker/dockerfile:1

FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

RUN chmod +x mvnw && ./mvnw -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app

RUN useradd --system --create-home --uid 10001 clinic
COPY --from=build /workspace/target/smart-clinic-0.0.1-SNAPSHOT.jar /app/app.jar
USER clinic

EXPOSE 8080

ENV SERVER_PORT=8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
