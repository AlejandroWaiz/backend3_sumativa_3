# Dockerfile multi-stage para construir todos los servicios
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copiar todo el proyecto
COPY pom.xml .
COPY eureka-server ./eureka-server
COPY api-gateway ./api-gateway
COPY ms-movimientos ./ms-movimientos
COPY ms-intereses ./ms-intereses
COPY ms-estados ./ms-estados
COPY ms-reportes ./ms-reportes

# Construir todos los módulos
RUN mvn clean package -DskipTests -q

# ============ EUREKA SERVER ============
FROM eclipse-temurin:17-jre AS eureka-server
WORKDIR /app
COPY --from=build /app/eureka-server/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]

# ============ API GATEWAY ============
FROM eclipse-temurin:17-jre AS api-gateway
WORKDIR /app
COPY --from=build /app/api-gateway/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

# ============ MS-MOVIMIENTOS ============
FROM eclipse-temurin:17-jre AS ms-movimientos
WORKDIR /app
COPY --from=build /app/ms-movimientos/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]

# ============ MS-INTERESES ============
FROM eclipse-temurin:17-jre AS ms-intereses
WORKDIR /app
COPY --from=build /app/ms-intereses/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]

# ============ MS-ESTADOS ============
FROM eclipse-temurin:17-jre AS ms-estados
WORKDIR /app
COPY --from=build /app/ms-estados/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]

# ============ MS-REPORTES ============
FROM eclipse-temurin:17-jre AS ms-reportes
WORKDIR /app
COPY --from=build /app/ms-reportes/target/*.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
