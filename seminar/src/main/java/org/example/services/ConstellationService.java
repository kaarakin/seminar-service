package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.domains.satellites.Satellite;
import org.example.domains.satellites.SatelliteConstellation;
import org.example.repository.ConstellationJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConstellationService {
    private final ConstellationJpaRepository repository;

    @Transactional
    public SatelliteConstellation createAndSaveConstellation(String name) {
        SatelliteConstellation constellation = new SatelliteConstellation(name);
        return repository.save(constellation);
    }

    @Transactional
    public void addSatelliteToConstellation(String constellationName, Satellite satellite) {
        SatelliteConstellation constellation = getConstellation(constellationName);
        constellation.addSattelite(satellite);
        repository.save(constellation);
        System.out.println("Добавлен спутник " + satellite.getName() + " в группировку " + constellationName);
    }

    @Transactional
    public void executeConstellationMission(String constellationName) {
        SatelliteConstellation constellation = getConstellation(constellationName);
        System.out.println("\n=== ВЫПОЛНЕНИЕ МИССИЙ ДЛЯ ГРУППИРОВКИ: " + constellationName + " ===");
        constellation.executeAllMissions();
        repository.save(constellation); // сохраняем изменённый заряд батарей
    }

    @Transactional
    public void activateAllSatellites(String constellationName) {
        SatelliteConstellation constellation = getConstellation(constellationName);
        System.out.println("\n=== АКТИВАЦИЯ СПУТНИКОВ В ГРУППИРОВКЕ: " + constellationName + " ===");
        for (Satellite satellite : constellation.getSatellites()) {
            satellite.activate();
        }
        repository.save(constellation);
    }

    @Transactional(readOnly = true)
    public void showConstellationStatus(String constellationName) {
        SatelliteConstellation constellation = getConstellation(constellationName);
        System.out.println("\n=== СТАТУС ГРУППИРОВКИ: " + constellationName + " ===");
        System.out.println("Количество спутников: " + constellation.getSatellites().size());
        for (Satellite satellite : constellation.getSatellites()) {
            System.out.println(satellite.getState());
        }
    }

    @Transactional(readOnly = true)
    public SatelliteConstellation getConstellation(String name) {
        return repository.findByConstellationName(name)
                .orElseThrow(() -> new RuntimeException("Группировка не найдена: " + name));
    }

    @Transactional(readOnly = true)
    public List<SatelliteConstellation> getAllConstellations() {
        return repository.findAll();
    }

    @Transactional
    public void removeSatelliteFromConstellation(String constellationName, String satelliteName) {
        SatelliteConstellation constellation = getConstellation(constellationName);
        constellation.getSatellites()
                .stream()
                .filter(s -> s.getName().equals(satelliteName))
                .findFirst()
                .ifPresent(s -> constellation.getSatellites().remove(s));
        repository.save(constellation);
    }

    @Transactional
    public void deleteConstellation(String name) {
        repository.deleteByConstellationName(name);
    }
}