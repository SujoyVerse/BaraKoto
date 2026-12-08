# Stage 1: Compile Pure Java sources & package runnable JAR (zero external dependencies)
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build

COPY src ./src

RUN mkdir -p out \
    && find src/main/java -name "*.java" > sources.txt \
    && javac --release 21 -encoding UTF-8 -d out @sources.txt \
    && cp -r src/main/resources/* out/ \
    && jar cfe app.jar bd.vara.Main -C out .

# Stage 2: Minimal JRE 21 Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /build/app.jar /app/app.jar
COPY data ./data

ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
