# Stage 1: Build the application (Cached & Efficient)
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copy pom.xml and download dependencies to leverage Docker layer caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN mvn package -DskipTests


# Stage 2: Tiny Runtime Image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 1. Create a non-root user and group
RUN addgroup -S spring && adduser -S spring -G spring

# 2. Pre-create logs directory and assign ownership to the spring user
RUN mkdir -p /app/logs && chown -R spring:spring /app

# 3. Copy only the built JAR
COPY --from=build /app/target/*.jar app.jar

# 4. Switch to the non-root user securely
USER spring

EXPOSE 8080

# Use standard array syntax for ENTRYPOINT
ENTRYPOINT ["java", "-jar", "app.jar"]