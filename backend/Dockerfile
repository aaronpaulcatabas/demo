# syntax=docker/dockerfile:1

# Build stage (Docker Official Maven image)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

# Cache Maven deps between builds (BuildKit)
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -e -DskipTests package

# Runtime stage (Docker Official Eclipse Temurin image)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/app.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
