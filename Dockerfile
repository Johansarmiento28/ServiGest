# Etapa 1: Compilación de ServiGest
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Etapa 2: Ejecución de ServiGest
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/*.jar /app/servigest.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar /app/servigest.jar"]

