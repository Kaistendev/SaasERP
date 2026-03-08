# Syntax: docker/dockerfile:1
# Build Stage
FROM eclipse-temurin:25-jdk-alpine as build
WORKDIR /workspace/app

# Copy gradle files
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Copy source code
COPY src src

# Make gradlew executable and build the application without running tests
RUN chmod +x ./gradlew
RUN ./gradlew build -x test

# Run Stage
FROM eclipse-temurin:25-jre-alpine
VOLUME /tmp

# Argument to specify the jar file
ARG JAR_FILE=/workspace/app/build/libs/*.jar

# Copy the built jar file from the build stage
COPY --from=build ${JAR_FILE} app.jar

# Expose port (default spring boot port)
EXPOSE 8080

# Environment variables that can be overridden by docker-compose
ENV SPRING_PROFILES_ACTIVE=prod

# Command to run the application
ENTRYPOINT ["java", "-jar", "/app.jar"]
