FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY intellispend-common/pom.xml intellispend-common/pom.xml
COPY auth-user-service/pom.xml auth-user-service/pom.xml
COPY finance-core-service/pom.xml finance-core-service/pom.xml
COPY ai-intelligence-service/pom.xml ai-intelligence-service/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY intellispend-common/src intellispend-common/src
COPY api-gateway/src api-gateway/src
RUN mvn -pl api-gateway -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/api-gateway/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
