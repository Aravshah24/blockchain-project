# ─────────────────────────────────────────────────────────────────
# Stage 1: Build — uses Gradle wrapper to compile and package the JAR
# ─────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /build

# Copy Gradle wrapper and dependency files first (layer caching)
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew

# Download dependencies (cached layer unless build.gradle changes)
RUN ./gradlew dependencies --no-daemon --quiet 2>/dev/null || true

# Copy source and build
COPY src ./src
RUN ./gradlew bootJar --no-daemon -x test

# ─────────────────────────────────────────────────────────────────
# Stage 2: Runtime — minimal JRE image for production
# ─────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Create uploads directory for invoice file storage
RUN mkdir -p /app/uploads/invoices

# Copy the built JAR from builder stage
COPY --from=builder /build/build/libs/*.jar app.jar

# Create non-root user for security
RUN groupadd -r cordatrade && useradd -r -g cordatrade cordatrade
RUN chown -R cordatrade:cordatrade /app
USER cordatrade

# Expose Spring Boot port
EXPOSE 8080

# JVM tuning for containerised environments
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
