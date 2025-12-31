FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY . .
# Give permission to mvnw (fixes permission denied error)
RUN chmod +x mvnw

# 2. Install Maven dependencies & build application
RUN ./mvnw dependency:go-offline
RUN ./mvnw clean package -DskipTests

EXPOSE 8080

CMD ["java", "-jar", "target/*.jar"]
