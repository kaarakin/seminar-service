package org.example.domains.satellites;

import java.util.ArrayList;
import java.util.List;

// Класс SatelliteConstellation соответствует спутниковой группировке
public class SatelliteConstellation {
    private final String constellationName;
    private final List<Satellite> satellites = new ArrayList<>();

    // Конструктор класса SatelliteConstellation принимает название спутниковой группировки
    public SatelliteConstellation(String constellationName) {
        this.constellationName = constellationName;
        System.out.println("Создана спутниковая группировка: " + constellationName);
    }

    // Геттер getConstellationName возвращает название спутниковой группировки
    public String getConstellationName() {
        return constellationName;
    }

    // Геттер getSatellites возвращает спутники, входящие в состав спутниковой группировки
    public List<Satellite> getSatellites() {
        return new ArrayList<>(satellites);
    }

    // Метод addSattelite добавляет спутник satellite в группировку спутников
    public void addSattelite(Satellite satellite) {
        if (satellite != null && !satellites.contains(satellite)) {
            satellites.add(satellite);
            System.out.println(satellite.getName() + " добавлен в группировку '" + constellationName + "'");
        }
    }

    // Метод executeAllMissions выполняет миссии всех спутников, входящих в состав спутниковой группировки
    public void executeAllMissions() {
        System.out.println("ВЫПОЛНЕНИЕ МИССИЙ ГРУППИРОВКИ " + constellationName.toUpperCase());
        System.out.println("=".repeat(50));

        for (Satellite satellite : satellites) {
            satellite.performMission();
        }
    }
}
