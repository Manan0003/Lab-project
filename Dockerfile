# Multi-stage Dockerfile for Thapar Campus Dispensary & Healthcare Management System
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

COPY src ./src
RUN mkdir -p bin \
    && find src/main/java -name "*.java" > sources.txt \
    && javac -encoding UTF-8 -d bin @sources.txt \
    && rm sources.txt

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /app/bin ./bin
COPY src/main/resources/web ./web
COPY data ./data

ENV PORT=8080
EXPOSE 8080

CMD ["sh", "-c", "exec java -cp bin com.college.dispensary.Main ${PORT:-8080}"]
