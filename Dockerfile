FROM eclipse-temurin:21-jdk AS builder

WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/

RUN chmod +x mvnw
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

ENV PORT=10000

COPY --from=builder /workspace/target/*.jar /app/app.jar

EXPOSE 10000

ENTRYPOINT ["sh", "-c", "java -jar /app/app.jar --server.port=${PORT}"]
