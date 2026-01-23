# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy JAR from build stage
COPY --from=build /app/target/authorizer-1.0-SNAPSHOT.jar app.jar
COPY --from=build /app/target/dependency-jars ./dependency-jars

# Set entrypoint
ENTRYPOINT ["java", "-jar", "app.jar"]
