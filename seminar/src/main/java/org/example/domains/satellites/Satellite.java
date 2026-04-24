package org.example.domains.satellites;

import org.example.constants.EnergySystemConstants;

// Абстрактный класс Satellite предоставляет абстракцию спутника
public abstract class Satellite {
    protected String    name;
    protected SatelliteState state;
    protected EnergySystem energy;

    // Конструктор абстрактного класса Satellite принимает название и уровень заряда спутника
    public Satellite(String name, double batteryLevel) {
        this.name       = name;
        this.energy     = EnergySystem.builder()
                .batteryLevel(batteryLevel)
                .lowBatteryThreshold(EnergySystemConstants.LOW_BATTERY_THRESHOLD)
                .maxBattery(EnergySystemConstants.MAX_BATTERY)
                .minBattery(EnergySystemConstants.MIN_BATTERY)
                .build();
        this.state      = new SatelliteState();
        System.out.println("Создан спутник: " + name + " (заряд" + (int)(getEnergy().getBatteryLevel() * 100) + "%)");
    }

    // Геттер getName возвращает название спутника
    public String getName() {
        return name;
    }

    // Геттер SatelliteState возвращает состояние спутника
    public SatelliteState getState() {
        return state;
    }

    // Геттер getEnergy возвращает уровень заряда  спутника
    public EnergySystem getEnergy() {
        return energy;
    }

    // Метод activate производит активацию спутника, возвращает true, если успешно, false, если не успешно
    public boolean activate() {
        if (state.activate(energy.hasSufficientPower())) {
            System.out.println("✅ " + name + ": Активация успешна");
            return true;
        }
        System.out.println("❌ " + name + ": Ошибка активации (заряд: " + (int)(getEnergy().getBatteryLevel() * 100) + "%)");
        return false;
    }

    // Метод deactivate производит деактивацию спутника
    public void deactivate() {
        if (state.isActive()) {
            state.deactivate();
            System.out.println("❌ " + name + ": Деактивирован");
        }
    }

    // Абстрактный метод performMission выполняет миссию спутника
    public abstract void performMission();
}
