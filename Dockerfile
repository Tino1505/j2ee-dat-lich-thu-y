# =====================================================================
# Multi-stage Dockerfile cho ứng dụng Cún Cưng (Spring Boot 3.5 / Java 21)
# =====================================================================

# Stage 1: Build Executable JAR bằng Maven + JDK 21
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime gọn nhẹ chỉ gồm JRE 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=builder /app/target/cun-cung-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod \
    DB_HOST=host.docker.internal \
    DB_PORT=1433 \
    DB_NAME=CunCungDB

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
