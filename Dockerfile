FROM maven:3.9.12-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -B -ntp spotless:check verify

FROM eclipse-temurin:21-jre-alpine
LABEL org.opencontainers.image.title="Cun Cung Customer Portal"
LABEL org.opencontainers.image.description="Pet profile, medical history, profile/OTP and shop portal for Cún Cưng"
LABEL org.opencontainers.image.source="https://github.com/Tino1505/j2ee-dat-lich-thu-y"
WORKDIR /app
RUN addgroup -S clinic && adduser -S clinic -G clinic && mkdir uploads && chown clinic:clinic uploads
COPY --from=build --chown=clinic:clinic /app/target/cun-cung-0.0.1-SNAPSHOT.jar app.jar
USER clinic:clinic
ENV SPRING_PROFILES_ACTIVE=demo SERVER_ADDRESS=0.0.0.0
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 CMD wget -qO- http://127.0.0.1:8080/actuator/health | grep -q '"status":"UP"'
ENTRYPOINT ["java","-jar","app.jar"]
