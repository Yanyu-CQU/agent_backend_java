FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress verify

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /src/target/agent-backend.jar ./agent-backend.jar
ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8081
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/agent-backend.jar"]
