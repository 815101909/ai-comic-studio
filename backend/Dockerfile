ARG REGISTRY=docker.io/library/
FROM ${REGISTRY}maven:3.9-eclipse-temurin-11 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -DskipTests -q package

FROM ${REGISTRY}eclipse-temurin:11-jre-jammy
WORKDIR /app
ENV TZ=Asia/Shanghai
COPY --from=build /app/target/*.jar /app/app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]
