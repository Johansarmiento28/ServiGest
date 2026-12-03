
# ==========================================
# SERVIGEST - BUILD CON MAVEN Y JAVA 25
# ==========================================

FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

# Copiar configuración y archivos del proyecto
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Dar permisos de ejecución a Maven Wrapper
RUN chmod +x mvnw

# Descargar dependencias
RUN ./mvnw dependency:go-offline -DskipTests

# Copiar código fuente
COPY src/ src/

# Compilar aplicación Spring Boot
RUN ./mvnw clean package -DskipTests


# ==========================================
# SERVIGEST - IMAGEN FINAL
# ==========================================

FROM eclipse-temurin:25-jre

WORKDIR /app

# Copiar JAR generado
COPY --from=build /app/target/*.jar /app/servigest.jar

# Puerto de la aplicación
EXPOSE 8080

# Ejecutar Spring Boot usando el puerto de Render
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar /app/servigest.jar"]
