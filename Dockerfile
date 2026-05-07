FROM node:22-bookworm-slim AS frontend-build

WORKDIR /workspace/frontend/agrotech-web

COPY frontend/agrotech-web/package.json frontend/agrotech-web/package-lock.json ./
RUN npm ci

COPY frontend/agrotech-web/ ./
RUN npm run build

FROM maven:3.9.11-eclipse-temurin-21 AS backend-build

WORKDIR /workspace/backend/agrotech-api

COPY backend/agrotech-api/.mvn .mvn
COPY backend/agrotech-api/mvnw ./
COPY backend/agrotech-api/pom.xml ./
RUN chmod +x mvnw

COPY backend/agrotech-api/src src
COPY --from=frontend-build /workspace/frontend/agrotech-web/dist/agrotech-web/browser/ src/main/resources/static/

RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=backend-build /workspace/backend/agrotech-api/target/agrotech-api-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
