# Etapa 1: compilar la página React
FROM node:22 AS frontend
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm install
COPY frontend/ ./
RUN npm run build

# Etapa 2: compilar el servidor Java y juntar todo
FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY src ./src
COPY --from=frontend /frontend/dist ./web
RUN javac -encoding UTF-8 -d out src/*.java
CMD ["java", "-cp", "out", "ServidorApi"]
