# Stage 1: Build the application
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copy the Gradle wrapper and its configuration
COPY gradlew .
COPY gradle gradle

# Copy build.gradle and settings.gradle
COPY build.gradle .
COPY settings.gradle .

# Copy the source code
COPY src src

# Make gradlew executable
RUN chmod +x gradlew

# Build the application
# Use --no-daemon for CI/CD environments
# Use --console=plain to avoid issues with some terminals
RUN ./gradlew bootJar --no-daemon --console=plain

# Stage 2: Create the final image
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the built JAR from the builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Expose the port the application runs on
EXPOSE 8181

# Set the entrypoint to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
