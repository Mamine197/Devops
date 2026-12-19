# Stage 1: Build with Maven
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package -DskipTests

# Stage 2: Runtime JRE non-root
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S teampilot && adduser -S teampilot -G teampilot
COPY --from=build /app/target/*.jar app.jar
RUN chown -R teampilot:teampilot /app
USER teampilot
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --retries=5 \
  CMD wget -qO- http://localhost:8080/actuator/health | grep -q '"status":"UP"' || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
