# ──────────────────────────────────────────
# Build stage
# ──────────────────────────────────────────
FROM gradle:8.11.1-jdk21 AS build
WORKDIR /app

# Сначала копируем только файлы зависимостей — слой кешируется
COPY build.gradle.kts settings.gradle.kts ./
COPY gradle gradle
RUN gradle dependencies --no-daemon 2>/dev/null || true

# Копируем исходники и собираем JAR (тесты пропускаем)
COPY --chown=gradle:gradle src src
RUN gradle bootJar -x test --no-daemon && \
    # Убираем всё лишнее из build/
    find /app/build/libs -name "*.jar" -not -name "*-plain.jar" | head -1 | \
    xargs -I{} cp {} /app/app.jar

# ──────────────────────────────────────────
# Run stage — минимальный JRE образ
# ──────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine

# Создаём непривилегированного пользователя
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Копируем только JAR
COPY --from=build /app/app.jar app.jar

# Меняем владельца
RUN chown appuser:appgroup app.jar

# Переключаемся на непривилегированного пользователя
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
