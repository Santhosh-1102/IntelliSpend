FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY intellispend-common/pom.xml intellispend-common/pom.xml
COPY auth-user-service/pom.xml auth-user-service/pom.xml
COPY finance-core-service/pom.xml finance-core-service/pom.xml
COPY ai-intelligence-service/pom.xml ai-intelligence-service/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY intellispend-common/src intellispend-common/src
COPY finance-core-service/src finance-core-service/src
RUN mvn -pl finance-core-service -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/finance-core-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
