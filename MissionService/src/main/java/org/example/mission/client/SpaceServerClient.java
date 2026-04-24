package org.example.mission.client;

import lombok.extern.slf4j.Slf4j;
import org.example.mission.dto.MissionRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * HTTP-клиент для взаимодействия с сервером (seminar).
 * Адрес сервера берётся из переменной окружения SERVER_URL.
 */
@Component
@Slf4j
public class SpaceServerClient {

    private final RestClient restClient;

    public SpaceServerClient(@Value("${server-url}") String serverUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(serverUrl)
                .build();
        log.info("SpaceServerClient инициализирован, server-url={}", serverUrl);
    }

    /**
     * Отправляет POST /space-operation-api/missions на сервер.
     */
    public void sendMission(MissionRequest request) {
        log.info("Отправка миссии на сервер: targetType={}, constellation={}, satellite={}",
                request.targetType(), request.constellationName(), request.satelliteName());

        ResponseEntity<Void> response = restClient.post()
                .uri("/space-operation-api/missions")
                .body(request)
                .retrieve()
                .toBodilessEntity();

        log.info("Ответ сервера: HTTP {}", response.getStatusCode());
    }

    /**
     * GET /space-operation-api/overview — получить сводку со всех группировок.
     */
    public String getOverview() {
        log.info("Запрос обзора системы с сервера");

        String overview = restClient.get()
                .uri("/space-operation-api/overview")
                .retrieve()
                .body(String.class);

        log.info("Получен обзор:\n{}", overview);
        return overview;
    }
}
