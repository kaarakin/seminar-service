package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.aop.LogExecutionTime;
import org.example.domains.requests.AddSatelliteRequest;
import org.example.domains.requests.MissionRequest;
import org.example.domains.satellites.Satellite;
import org.example.domains.satellites.SatelliteParam;
import org.example.repository.ConstellationRepository;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class SpaceOperationCenterService {
    private final ConstellationService constellationService;
    private final SatelliteService satelliteService;

    @LogExecutionTime
    public void addSatellite(AddSatelliteRequest request) {
        try {
            constellationService.showConstellationStatus(request.constellationName());
        } catch (Exception e) {
            constellationService.createAndSaveConstellation(request.constellationName());
        }

        for (SatelliteParam param : request.satelliteParams()) {
            Satellite satellite = satelliteService.createSatellite(param);
            constellationService.addSatelliteToConstellation(request.constellationName(), satellite);
        }
    }

    @LogExecutionTime
    public void executeMission(MissionRequest request) {
        switch (request.targetType()) {
            case CONSTELLATION -> {
                constellationService.activateAllSatellites(request.constellationName());
                constellationService.executeConstellationMission(request.constellationName());
            }
            case SINGLE_SATELLITE -> {
                var constellation = constellationService.getConstellation(request.constellationName());
                var satellite = constellation.getSatellites().stream()
                        .filter(s -> s.getName().equals(request.satelliteName()))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Спутник не найден: " + request.satelliteName()));
                satellite.activate();
                satellite.performMission();
            }
        }
    }

    @LogExecutionTime
    public String getSystemOverview() {
        var allConstellations = constellationService.getAllConstellations();
        StringBuilder sb = new StringBuilder("=== СИСТЕМНАЯ СВОДКА ===\n");
        sb.append("Всего группировок: ").append(allConstellations.size()).append("\n");
        allConstellations.values().forEach(cons -> {
            sb.append(" Группировка '").append(cons.getConstellationName())
                    .append("': спутников").append(cons.getSatellites().size()).append("\n");
            cons.getSatellites().forEach(sat ->
                    sb.append("     - ").append(sat.getName())
                            .append(" [").append(sat.getState().isActive() ? "Активен" : "Неактивен")
                            .append("], заряд: ").append((int)(sat.getEnergy().getBatteryLevel()*100)).append("%\n")
                    );
        });
        return sb.toString();
    }

    @LogExecutionTime
    public void decommissionSatellite(String constellationName, String satelliteName) {
        var constellation = constellationService.getConstellation(constellationName);

        Satellite satellite = constellation.getSatellites().stream()
                .filter(s -> s.getName().equals(satelliteName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "Спутник не найден: " + satelliteName));

        satellite.deactivate();

        constellationService.removeSatelliteFromConstellation(constellationName, satelliteName);
    }
}
