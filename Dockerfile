FROM eclipse-temurin:21-jdk-jammy AS build

WORKDIR /workspace

RUN apt-get update \
  && apt-get upgrade -y \
  && rm -rf /var/lib/apt/lists/*

# Pre-fetch dependencies (better layer caching)
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -Dmaven.test.skip=true dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -Dmaven.test.skip=true package


FROM eclipse-temurin:21-jre-jammy AS runtime

WORKDIR /app

RUN apt-get update \
  && apt-get upgrade -y \
  && rm -rf /var/lib/apt/lists/* \
  && useradd -u 10001 -r -s /usr/sbin/nologin appuser \
  && chown -R appuser:appuser /app

COPY --from=build /workspace/target/*.jar /app/app.jar

USER 10001
EXPOSE 8080

ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
