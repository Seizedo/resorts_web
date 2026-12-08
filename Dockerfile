FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /build
COPY demo/pom.xml pom.xml
RUN mvn -B -ntp dependency:go-offline
COPY demo/src src
RUN mvn -B -ntp verify

FROM eclipse-temurin:21-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
RUN groupadd --system resorts && useradd --system --gid resorts --home /app resorts
WORKDIR /app
COPY --from=build --chown=resorts:resorts /build/target/resorts-web-1.0.0.jar app.jar
USER resorts
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70.0 -Dfile.encoding=UTF-8"
ENTRYPOINT ["java","-jar","/app/app.jar"]
