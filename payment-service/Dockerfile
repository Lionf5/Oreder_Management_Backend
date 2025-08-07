FROM maven:3.9.5-eclipse-temurin-17 AS build

WORKDIR /app

# Copy the entire project structure
COPY . .

# Build the application
RUN mvn clean package -pl payment-service -am -DskipTests

# Runtime stage
FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy the built jar from build stage
COPY --from=build /app/payment-service/target/payment-service-1.0.0.jar app.jar

# Create a non-root user
RUN addgroup --system javauser && adduser --system --ingroup javauser javauser

# Change ownership of the app directory
RUN chown -R javauser:javauser /app

# Switch to non-root user
USER javauser

# Expose the port
EXPOSE 8082

# Run the application
CMD ["java", "-jar", "app.jar"] 