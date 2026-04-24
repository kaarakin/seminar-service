package org.example.mission.controller;

import lombok.RequiredArgsConstructor;
import org.example.mission.dto.MissionRequest;
import org.example.mission.service.MissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST API сервиса миссий.
 * Принимает запросы от внешних клиентов и пересылает их на сервер группировок.
 */
@RestController
@RequestMapping("/mission-api")
@RequiredArgsConstructor
public class MissionController {

    private final MissionService missionService;

    /**
     * Отправить миссию на сервер.
     * Пример тела запроса:
     * {
     *   "targetType": "CONSTELLATION",
     *   "constellationName": "Alpha",
     *   "satelliteName": null
     * }
     */
    @PostMapping("/execute")
    public ResponseEntity<Void> executeMission(@RequestBody MissionRequest request) {
        missionService.executeMission(request);
        return ResponseEntity.ok().build();
    }

    /**
     * Получить обзор всех спутниковых группировок с сервера.
     */
    @GetMapping("/overview")
    public ResponseEntity<String> getOverview() {
        String overview = missionService.getSystemOverview();
        return ResponseEntity.ok(overview);
    }
}
