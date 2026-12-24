#############################
# 1️⃣  BUILD STAGE (Maven) #
#############################
FROM maven:3.9.8-eclipse-temurin-11 AS builder

# Set the working directory inside the container
WORKDIR /app

# Copy the Maven project file and the source tree
COPY pom.xml .
# COPY the whole src directory – this includes the Spring Java classes
# and the static web assets (html/css/js)
COPY src ./src

# Run a normal Maven package, skipping tests (you can remove -DskipTests
# if you want the tests to run inside the container)
RUN mvn -B package -DskipTests

#############################
# 2️⃣  RUN STAGE (JRE only) #
#############################
FROM eclipse-temurin:11-jre-alpine   # Small Alpine‑based Java 11 runtime

# Create a non‑root user for security (optional but recommended)
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy the jar produced in the build stage
# The spring‑boot‑maven‑plugin produces a jar named <artifact>-<version>.jar
# we reference it with the wildcard copy
COPY --from=builder /app/target/aegaa-shampoo-0.0.1-SNAPSHOT.jar app.jar

# Copy the static web files into a folder that will be served by Spring Boot’s
# default "static" location (src/main/resources/static).  Spring Boot will
# serve them at the root context path (/).
COPY --from=builder /app/src/main/resources/web /app/static

# Expose the port Spring Boot will listen on
EXPOSE 8080

# Drop privileges to the non‑root user
USER appuser

# Entry point: run the Spring Boot application
ENTRYPOINT ["java","-jar","app.jar"]