# ══════════════════════════════════════════════════════════════════════════════
# Stage 1 — BUILD
# We use a full JDK + Gradle image only for compiling. This image (~500 MB)
# is discarded after building; it never ends up in the final image.
# ══════════════════════════════════════════════════════════════════════════════
FROM gradle:8.7-jdk17 AS builder

WORKDIR /workspace

# Copy dependency descriptors FIRST and resolve dependencies in a separate layer.
# Docker caches this layer and only re-runs it when build.gradle / settings.gradle change.
# Without this trick, every code change would re-download all JARs.
COPY settings.gradle build.gradle ./
RUN gradle dependencies --no-daemon || true

# Now copy the source code and build the fat JAR
COPY src ./src
RUN gradle bootJar --no-daemon


# ══════════════════════════════════════════════════════════════════════════════
# Stage 2 — RUNTIME
# Only the JRE (smaller) plus the JAR from Stage 1.
# The build tooling (Gradle, source files, .gradle cache) stays behind.
# ══════════════════════════════════════════════════════════════════════════════
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy ONLY the assembled JAR from the builder stage.
# The * glob handles the dynamic version suffix in the filename.
COPY --from=builder /workspace/build/libs/*.jar app.jar

# Document which port the app listens on (doesn't actually publish it —
# that's done in docker-compose.yml with the `ports:` key).
EXPOSE 8080

# JVM flags explained:
#   -XX:+UseContainerSupport   — respect cgroup CPU/memory limits (default in JDK 8u191+)
#   -XX:MaxRAMPercentage=75.0  — use up to 75% of container RAM for the JVM heap
#   -Djava.security.egd=…      — faster random seed source; reduces startup time
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
