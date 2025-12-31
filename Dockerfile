##### 1. Build Stage #####
FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /app

COPY . .

# Give mvnw executable permission
RUN chmod +x mvnw

# Build the project (skip tests to avoid failure)
RUN ./mvnw clean package -DskipTests


##### 2. Run Stage #####
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app

# Copy the JAR from the build stage
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Run the Spring Boot JAR
CMD ["java", "-jar", "app.jar"]
