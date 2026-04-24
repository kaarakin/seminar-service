package org.example.mission.dto;

/**
 * Запрос на выполнение миссии — зеркалит структуру сервера.
 */
public record MissionRequest(
        MissionTargetType targetType,
        String constellationName,
        String satelliteName
) {}
