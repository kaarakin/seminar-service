package org.example.mission.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.mission.client.SpaceServerClient;
import org.example.mission.dto.MissionRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MissionService {

    private final SpaceServerClient serverClient;

    /**
     * Делегирует выполнение миссии на сервер через HTTP.
     */
    public void executeMission(MissionRequest request) {
        log.info("MissionService: выполнение миссии {}", request);
        serverClient.sendMission(request);
    }

    /**
     * Запрашивает у сервера текущий обзор всех группировок.
     */
    public String getSystemOverview() {
        return serverClient.getOverview();
    }
}
