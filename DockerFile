FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# Copy Maven wrapper and config first (for better caching)
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Resolve dependencies (cached in future builds)
RUN ./mvnw dependency:go-offline -B

# Copy source after dependencies resolved
COPY src ./src

# Build the app
RUN ./mvnw clean package -DskipTests

# =========================
# Run Stage
# =========================
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy the jar from build stage
COPY --from=build /app/target/*.jar app.jar

# Render sets PORT env var dynamically
EXPOSE 8080

# Pass PORT to Spring Boot
ENV PORT=8080

ENTRYPOINT ["java", "-jar", "app.jar"]
