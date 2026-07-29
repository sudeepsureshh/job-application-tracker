# ── build stage ───────────────────────────────────────────
# The JDK and Maven exist only here. Nothing from this stage
# reaches the final image except the jar.
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build

# Copy the pom alone first. Docker caches layers, so while pom.xml
# is unchanged this dependency download is reused and a code-only
# change rebuilds in seconds rather than minutes.
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B


# ── runtime stage ─────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine

# su-exec drops privileges from the entrypoint script.
RUN apk add --no-cache su-exec

RUN addgroup -S outbox && adduser -S outbox -G outbox

WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
COPY entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh && chown -R outbox:outbox /app

# No USER directive on purpose: the container starts as root so the
# entrypoint can chown the mounted volume, then hands off to the
# 'outbox' user. The JVM itself never runs as root.

EXPOSE 8080

# Container memory limits are invisible to the JVM by default — it
# reads the host's memory, sizes the heap far too large, and gets
# OOM-killed. This makes it respect the container's limit.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["/entrypoint.sh"]