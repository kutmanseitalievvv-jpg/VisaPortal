FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -ntp clean verify

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN mkdir /app/db && chown 10001:10001 /app/db
COPY --from=build /build/target/*.jar /app/visa-portal.jar
USER 10001:10001
ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8999
ENTRYPOINT ["java", "-jar", "/app/visa-portal.jar"]
