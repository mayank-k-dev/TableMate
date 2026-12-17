FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app

ENV PORT=80

RUN groupadd -r spring && useradd -r -g spring spring \
    && keytool -list -cacerts -storepass changeit | grep -qi "isrg"

COPY --from=build /app/target/restaurant-backend-*.jar /app/app.jar
RUN chown spring:spring /app/app.jar

USER spring
EXPOSE 80

ENTRYPOINT ["sh", "-c", "exec java -XX:+UseSerialGC -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/urandom -Dserver.port=${PORT:-80} -jar /app/app.jar"]
