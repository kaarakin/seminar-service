# ──────────────────────────────────────────
# Build stage
# ──────────────────────────────────────────
FROM gradle:8.11.1-jdk21 AS build
WORKDIR /app

COPY build.gradle.kts settings.gradle.kts ./
COPY gradle gradle
RUN gradle dependencies --no-daemon 2>/dev/null || true

COPY --chown=gradle:gradle src src
RUN gradle bootJar -x test --no-daemon && \
    find /app/build/libs -name "*.jar" -not -name "*-plain.jar" | head -1 | \
    xargs -I{} cp {} /app/app.jar

# ──────────────────────────────────────────
# Run stage
# ──────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

COPY --from=build /app/app.jar app.jar

RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 9091

ENTRYPOINT ["java", "-jar", "app.jar"]
