FROM ubuntu:latest
LABEL authors="israelmerlyn"
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

COPY pom.xml .
COPY src ./src

# Metodo para compilar el proyecto y generar el .jar (omitimos los tests)
RUN mvn clean package -DskipTests

# --- ETAPA 2: PRODUCCIÓN ---
# Definimos la imagen super ligera que SOLO tiene el JRE de Java 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Traemos el .jar compilado de la etapa anterior
COPY --from=builder /app/target/*.jar app.jar

# Exponemos el puerto
EXPOSE 8080

# Metodo que levanta la aplicacion cuando el contenedor inicie
ENTRYPOINT ["java", "-jar", "app.jar"]