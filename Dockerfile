# ── build stage ───────────────────────────────────────────
# The JDK and Maven only exist here. Nothing from this stage
# reaches the final image except the jar, which keeps the
# runtime small and reduces what an attacker could use.
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build

# Copy the pom alone first. Docker caches each layer, so as long
# as pom.xml is unchanged this dependency download is reused and
# a code-only change rebuilds in seconds rather than minutes.
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B


# ── runtime stage ─────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine

# Run as a non-root user. If the app is ever compromised, the
# attacker lands as 'outbox' rather than root.
RUN addgroup -S outbox && adduser -S outbox -G outbox

WORKDIR /app
COPY --from=build /build/target/*.jar app.jar

# Where the persistent volume gets mounted. Created here so the
# directory exists and is writable even before anything mounts.
RUN mkdir -p /data/outbox-files && chown -R outbox:outbox /data /app

USER outbox

EXPOSE 8080

# Container memory is capped by the platform, and the JVM does not
# see that cap by default — it reads the host's memory and sizes the
# heap far too large, then gets OOM-killed. This flag makes the JVM
# respect the container limit.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
