FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY gradlew gradle.properties settings.gradle ./
COPY gradle ./gradle
COPY app/build.gradle ./app/build.gradle
COPY app/src ./app/src
RUN --mount=type=cache,target=/root/.gradle,sharing=locked sh ./gradlew --no-daemon :app:bootJar

FROM eclipse-temurin:25-jre

RUN apt-get update \
 && apt-get install -y --no-install-recommends python3 \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --system --uid 10001 appuser \
 && mkdir -p /data/plugins \
 && chown appuser /data/plugins

WORKDIR /app

COPY --from=build /src/app/build/libs/gateway.jar gateway.jar
USER appuser

HEALTHCHECK --interval=10s --timeout=3s --start-period=60s \
  CMD python3 -c "import urllib.request as u; u.urlopen('http://127.0.0.1:9090/actuator/health', timeout=2)" || exit 1

ENTRYPOINT ["java", "-jar", "gateway.jar"]
