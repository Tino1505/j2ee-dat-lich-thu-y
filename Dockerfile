FROM maven:3.9.12-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp spotless:check verify

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S clinic && adduser -S clinic -G clinic && mkdir uploads && chown clinic:clinic uploads
COPY --from=build --chown=clinic:clinic /app/target/cun-cung-0.0.1-SNAPSHOT.jar app.jar
USER clinic:clinic
ENV SPRING_PROFILES_ACTIVE=demo SERVER_ADDRESS=0.0.0.0
EXPOSE 8080
HEALTHCHECK --interval=30s --start-period=30s CMD wget -qO- http://127.0.0.1:8080/actuator/health | grep -q '"status":"UP"'
ENTRYPOINT ["java","-jar","app.jar"]
